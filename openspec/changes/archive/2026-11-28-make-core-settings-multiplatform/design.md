# Design: make-core-settings-multiplatform

## Context

- **`core:settings`** is an Android library with 8 files:
  - `NumberFormatType` (`WITHOUT_ANY_SEPARATOR`, `WITH_COMMA_SEPARATOR`, stored by ordinal) and
    `toEnumValue`;
  - the interfaces `NumberFormatRepository` (`formatForDisplay`, `formatForEditing` ×2,
    `parseToDouble`) and `NumberFormatSettingRepository`;
  - `NumberFormatSettingsDatastore`, a DataStore file `expense_manager_settings` with the int key
    `number_format_type`, listed in the backup rules;
  - `NumberFormatRepositoryImpl` and `ApplicationNumberFormatter` (`java.text.NumberFormat`,
    caches keyed by `Locale`);
  - the Koin module, which registers `NumberFormatSettingRepository` twice; the second
    registration replaces the first.
- **The locale is captured once.** `NumberFormatRepositoryImpl(locale = Locale.getDefault(), …)`
  is a Koin `single`, so the locale is the one at first use. `LocaleRepositoryImpl` switches the
  app language with `AppCompatDelegate.setApplicationLocales`. That recreates the activity but
  not the process, so the singleton keeps the old locale.
- **The current setting** lives in a plain `var` that a collector on `Dispatchers.Main` updates.
- **Tests:** core:data's `NumberFormatRepositoryImplTest` already checks round trips for 5
  locales (US, DE, FR, hi-IN, ar), 8 values and both settings, plus parsing and display cases.
  Tests elsewhere construct `NumberFormatRepositoryImpl(locale = …, numberFormatSettingRepository = …, coroutineScope = …)`.

## Goals / Non-Goals

**Goals:**
- One shared implementation of the rules, with only the locale's number symbols per platform.
- iOS formats and parses amounts the way Android does, proven by the same tests.
- Formats follow the current locale, including right after an in-app language switch.
- No change to the stored setting or its file.

**Non-Goals:**
- Currency symbols or currency formatting.
- CSV/PDF export amounts (`toTrimAmount`).
- Koin on iOS.
- A pure Kotlin formatter with its own locale data.

## Decisions

### D1. Shared rules in commonMain, locale symbols behind `LocaleNumberFormats`
`NumberFormatRepositoryImpl` moves to `commonMain`. The platform part is one interface, created
for a locale and cached per locale:
```kotlin
interface LocaleNumberFormats {
    fun format(value: Double, grouping: Boolean, minFractionDigits: Int): String  // max 2 digits
    fun parse(text: String, grouping: Boolean): Double?                          // whole string or null
}
```
- **Display, no grouping:** `format(v, grouping = false, minFractionDigits = 1)`.
- **Display, grouping:** `format(v, true, 0)`.
- **Editing:** `format(v, false, 0)`.
- **Parse:**
  1. `parse(t, grouping = false)`;
  2. then plain `t.toDoubleOrNull()` matching `PLAIN_NUMBER`;
  3. then `parse(t, grouping = true)`.

  This is exactly the current order.
- **Android (`androidMain`):** `java.text.NumberFormat.getNumberInstance(locale)` with the same
  settings as `ApplicationNumberFormatter`. Each call clones the cached instance, because
  NumberFormat isn't thread-safe. Parsing uses `ParsePosition` and accepts only a full parse.
- **iOS (`iosMain`):** `NSNumberFormatter` with `NSNumberFormatterDecimalStyle`, the locale,
  `usesGroupingSeparator`, `minimumFractionDigits`, `maximumFractionDigits = 2`, half-even
  rounding (Java's default), and `lenient = false`, so `numberFromString` rejects partial input.
  Each call creates its own formatter from cached settings, because NSNumberFormatter isn't safe
  to share across threads.

*Alternatives:*
- `expect class` for the whole repository: it duplicates the parse order and rules on each
  platform, so they could drift. Rejected.
- Pure Kotlin with its own separator and grouping data: it re-creates CLDR data (Indian lakh
  grouping, Arabic separators) that both platforms already have. Rejected 29 Nov.

### D2. Locale resolved per call (the bug fix)
- The repository takes `locale: () -> PlatformLocaleKey` instead of a `Locale` value. It looks
  up `LocaleNumberFormats` in a small per-locale cache: a plain map behind a lock, keyed by the
  locale's language tag.
- **Android default:** `AppCompatDelegate.getApplicationLocales()[0]` when the app has its own
  language, otherwise `Locale.getDefault()`.
- **iOS default:** `NSLocale.currentLocale`. iOS restarts the app when its language changes in
  Settings, so the locale is current anyway.
- Formatting happens when screens compose. The language switch recreates the activity, so every
  screen re-formats with the new locale. Nothing needs to observe the change.

*Alternative:* re-create the singleton on locale change (Koin reload). That's more machinery,
and code that kept a reference would still hold the old instance. Rejected.

### D3. Setting flow in shared code
The current setting stays in a field that a collector updates. In common code it becomes
`kotlin.concurrent.Volatile` instead of a plain `var`. The default scope stays
`Dispatchers.Main + SupervisorJob()`, which exists on Android and iOS; tests pass
`Dispatchers.Unconfined` as today.

### D4. Same names for existing callers
`NumberFormatRepositoryImpl` keeps its package. `androidMain` adds a factory function with the
old parameter list, `NumberFormatRepositoryImpl(locale: Locale = …, numberFormatSettingRepository, coroutineScope = …)`,
which fixes the locale for that instance. Tests that pass `locale = Locale.US` keep compiling and
keep meaning "this locale". `ApplicationNumberFormatter` becomes `internal`; nothing outside
core:settings uses it.

### D5. Contract test in commonTest
- `NumberFormatContractTest` contains the existing cases with values and locales unchanged.
  `expect fun localeFormatsFor(tag: String): LocaleNumberFormats` creates them per platform:
  `Locale.forLanguageTag` on the JVM, `NSLocale(localeIdentifier = tag.replace('-', '_'))` on iOS.
- Exact-string checks are kept only where Android and iOS give the same text: US and DE
  separators, no scientific notation, and two decimals. Other locales get round-trip checks,
  because the separator characters can differ between ICU versions, for example U+202F vs
  U+00A0 in French grouping.
- A new case checks that changing the locale provider's answer changes the next result, which
  is the bug fix.
- The JVM host test runs on the desktop JDK, as the core:data test does today. Android's ICU is
  covered by the phone smoke test.

### D6. Settings store shared, file unchanged
`NumberFormatSettingsDatastore` takes a `DataStore<Preferences>` (core artifact) and moves to
`commonMain` unchanged.
- Android keeps `preferencesDataStore("expense_manager_settings")`, which the backup rules list.
- iOS opens `expense_manager_settings.preferences_pb` through core:datastore's
  `createDataStore`, with core:datastore as an `iosMain` dependency, so the file location rule
  lives in one place.
- `StoreRoundTripTest` writes and reads both settings on a temporary file, on both platforms.

### D7. Release notes on the long-lived branch
- The fix is visible, so it gets "What's new" notes for the next version, 1.4.34 (`main` is at
  1.4.33), per CLAUDE.md.
- That's one line in all 16 `strings.xml` files, a `WhatsNewRelease("1.4.34", …)` entry, and
  the same line in the 17 Play `default.txt` files.
- If `main` releases 1.4.34 before this branch merges, the notes move to the then-next version
  at merge time; the roadmap records this.

*Alternative:* fix the bug on `main` directly. It would ship sooner, but you chose to fix it in
this change (29 Nov).

## Risks / Trade-offs

- **iOS formats a locale differently from Android** → the contract test runs on both. Exact
  strings are checked only where they're stable, and round trips everywhere; real differences
  show up on the simulator.
- **NSNumberFormatter's rounding of binary doubles differs from Java's** (for example 12.345) →
  the test values avoid exact ties at the third decimal, and both platforms use half-even.
  Values that aren't ties round the same way.
- **`AppCompatDelegate.getApplicationLocales()` is empty when the app follows the system** →
  fall back to `Locale.getDefault()`. The smoke test switches language in both directions,
  including back to system default.
- **The per-call locale lookup costs time** → it's a cache hit after the first call per locale.
  Formatting already clones a NumberFormat on every call.
- **Release notes conflict with `main` at merge** → D7.

## Migration Plan

1. Group 1: the module becomes KMP; the store, interfaces and shared impl move to `commonMain`;
   the Android formats; the factory for existing callers. Android is green.
2. Group 2: the locale per call, plus the contract test (on the JVM).
3. Group 3: the iOS formats and factory; the contract and store tests on the simulator; CI.
4. Release notes and docs, then the final verification, including switching languages on a phone.

**Rollback:** revert the commits. No stored data changes.

## Found while applying

- **D2:** the Android locale comes from `Locale.getDefault()` on every call, not from
  `AppCompatDelegate.getApplicationLocales()` first. On Android 13+ that call goes to the system
  locale service each time, and it would run for every amount shown. AppCompat sets the default
  locale itself when it applies an in-app language. The phone test confirmed amounts switch
  straight away in both directions (German and back to system default).
- **D2:** the repository takes `formats: () -> LocaleNumberFormats` (the platform resolves the
  locale and caches per locale) instead of a locale key with a cache in common code. Same
  behaviour, and less code in common.
- **D1:** iOS creates an `NSNumberFormatter` per call; on Android the cache holds one
  `NumberFormat` per locale, grouping and decimals, cloned per call. The contract test passed on
  the simulator on the first run (7/7), with the exact strings unchanged.
- **Build:** an `iosMain` dependency needs Kotlin's `iosMain` accessor; `getByName("iosMain")`
  fails, because the default hierarchy creates the source set later.
- **4.4:** `checkReleaseNotes` checks only the current version (1.4.33 until CI bumps it). The
  1.4.34 notes were checked with the same rules by a script.
