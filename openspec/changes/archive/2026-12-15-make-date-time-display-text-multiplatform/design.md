# Design: make-date-time-display-text-multiplatform

## Context

`core/common/.../utils/DateTimeDisplay.kt` (≈140 lines) holds the user-facing date/time text.
It reads `DateTimeDisplaySettings.current` (a `StateFlow<DateTimeFormat>` bound at app start by
`AppInitializer`; `MainActivity`'s splash waits for `isLoaded`) and formats with a cached
`ThreadSafeDateFormat` per pattern: numeric patterns with `Locale.US` (Western digits), patterns
with month names or AM/PM with `Locale.getDefault()` (follows the in-app language), always the
device zone. "System" time format asks Android's `DateFormat.is24HourFormat(context)`.
`DateFormatType`/`TimeFormatType` (patterns) are already shared in core:settings.

Callers: `toDisplayDate` 10 files, `toDisplayTime` 5, `displayTimeOf` 3, `isDisplay24Hour` 4,
`dayKeyToDisplayDate` 1 (`TransactionItem`), `DateTimeDisplaySettings` 3 (`AppInitializer`,
`MainActivity`, `NotificationCentreScreen`). `DateTimeDisplayTest` (core:common, 113 lines) pins
all formats, Arabic month names with Western digits, and "system" 24-hour.

## Decisions

### D1. Shared rules in core:settings, one platform formatting hook (decided 14 Dec)
core:settings `commonMain` package `…core.settings.display` gets `DateTimeDisplaySettings` and the
display functions, same names and parameters. Formatting goes through
`internal expect fun formatDateTime(epochMillis: Long, pattern: String, localeTag: String?, timeZoneId: String?): String`
(`timeZoneId` null = the device's zone, the only value the app passes; tests pass `"UTC"`).
- *Pure Kotlin with our own month-name tables*: lost (14 Dec); 16 languages of month names and
  day-period words to keep in step with the OS.
- *A new module*: lost; core:settings owns the setting and already has the `expect`/`actual`
  pattern (`currentLocaleNumberFormats`) for the locale's number symbols.

### D2. Android's `actual` is today's code
`ThreadSafeDateFormat`'s per-thread cache (keyed by locale and zone) moves into core:settings
`androidMain` as is; `localeTag = "en-US"` → `Locale.US`, `null` → `Locale.getDefault()`. Same
`SimpleDateFormat`, same inputs, so the same text.

### D3. iOS uses `NSDateFormatter`
`dateFormat = pattern` (both use Unicode/LDML pattern letters for `dd/MM/yyyy`, `d MMM yyyy`,
`MMMM dd, yyyy`, `hh:mm a`, `HH:mm`), `locale = NSLocale(localeIdentifier = "en_US_POSIX")` for
`"en-US"` (fixed, ignores user overrides) or `NSLocale.currentLocale`, `timeZone =
NSTimeZone.systemTimeZone` (or the given zone); a new formatter per call (it isn't safe to share across threads,
as `NSNumberFormatter` in core:settings).
`systemUses24HourClock()`: `NSDateFormatter.dateFormatFromTemplate("j", 0u, currentLocale)` has
no `a` → 24-hour.
- Risk: `NSDateFormatter` and `SimpleDateFormat` differ for some locale's short month form (e.g.
  a trailing period) → the contract test pins English only; other languages are the OS's own
  text by design, checked in the iOS smoke app later.

### D4. core:common forwards, callers unchanged
core:common's functions and `DateTimeDisplaySettings` become one-line forwards to core:settings
(it already `api`-depends on core:settings). `bind(context, formats, scope)` keeps its signature
and passes `{ DateFormat.is24HourFormat(appContext) }`. `Date.toDisplayDate(java.util.Date)` stays
in core:common.
- *Change the 20 caller files' imports now*: lost; no benefit on Android, bigger diff. Features
  switch to core:settings' functions when they move to shared code.
- Risk: two objects named `DateTimeDisplaySettings` → core:common's becomes a forwarding
  `object` whose `current`/`isLoaded`/`set` delegate, so there is one state; checked by
  `DateTimeDisplayTest` (it calls `set` and reads through the functions).

### D5. `TransactionItem` moves now
It only needed `dayKeyToDisplayDate` (D1) and `getColorValue` (`android.graphics.Color`), which
becomes `parseColorIntOr(default)` in core:foundation: `""`/`null` → default, unparseable →
default, else `parseColorInt()`; default black, as `getColorValue`.
`SharedHelpersEquivalenceTest` gains cases comparing it with `getColorValue`. Preview to
`androidMain/…/TransactionItemPreviews.kt`. core:designsystem `commonMain` depends on
core:settings.

## Risks

- A JVM-only call slips into shared code → the iOS compiles in every verify task.
- The splash screen's `isLoaded` wait breaks → `isLoaded` is the shared object's; phone test opens
  the app cold.
- The contract test can't change iOS's system zone → `formatDateTime` takes an optional zone
  (D1); the test formats in UTC on both platforms, the app always passes null (device zone), and
  Android's null path is today's code, pinned by `DateTimeDisplayTest`.

## Migration and rollback

No stored data. Rollback = revert the commits; a release containing this change can be rolled
back freely.

## Found while applying

- **Group 1:** iOS compiled first time (`NSDateFormatter.dateFormatFromTemplate`,
  `NSTimeZone.timeZoneWithName`), 15 Dec.
- **Group 2:** `DateTimeDisplayTest` 8/8 unchanged, `DateTimeDisplayContractTest` 6/6 on the JVM
  and the iOS simulator, `CsvLegacyEquivalenceTest` 6/6 through the forwarding object.
- **Group 3:** `TransactionItem` also called `String.format("#%08X", tertiary.toArgb())` to give
  transfer rows the theme's tertiary colour as a string, which `getColorValue` parsed back. It now
  uses `Int.toArgbHexString()` (core:foundation), pinned against `String.format` by
  `SharedHelpersEquivalenceTest`.
- **Final verification (15 Dec):** full Android build, tests, lint and spotless green;
  `bundleRelease` 14,651,781 bytes (2,818 below 19b's 14,654,599); iOS `allTests` for core:settings,
  core:designsystem, core:data and :shared plus the framework link green; phone test passed.
  Archived by hand (the OpenSpec CLI isn't reachable from Claude's shell).

