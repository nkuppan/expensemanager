# Design: add-ios-platform-repositories

## Context

- `CountryRepositoryImpl(context, json, dispatchers)` reads `assets/countries.json` (155 KB, 246
  countries) and decodes it with the shared DTOs (`decodeCountries`, kotlinx.serialization since
  change 3). `CountriesJsonTest` (androidHostTest) checks every field against the raw JSON.
- `CalendarWeeksRepositoryImpl` returns `Calendar.getInstance()` at the instant,
  `getActualMaximum(WEEK_OF_MONTH)` / `(WEEK_OF_YEAR)`: the device's zone and the locale's first day
  of the week and minimal days in the first week.
- `DevicePropertyRepositoryImpl` (Android) uses `Build`, `PackageManager` and `TelephonyManager`.
- Users: `GetCountriesUseCase`, `PreselectCountryCurrencyUseCase` (countries + region guesses),
  `GetAverageDataUseCase` (week counts), About (app version).

## Goals / Non-Goals

**Goals:** the three repositories on iOS; Android identical; the logic that can be shared, shared.

**Non-Goals:** a SIM/network region on iOS; theme, locale, export on iOS; Android behaviour changes.

## Decisions

### D1. countries.json compiled in
- `generateCountriesJson` (core/data build file) reads `src/androidMain/assets/countries.json` and
  writes `CountriesJson.kt` into `build/generated/countriesJson/commonMain`:
  `internal val COUNTRIES_JSON: String by lazy { listOf("…", "…").joinToString("") }`, chunks of at
  most 8 000 characters (well under the 65 535-byte JVM constant limit for any UTF-8 text), escaped
  for a Kotlin string literal. The folder is added to commonMain; lint tasks depend on the task (as
  with the backup fixtures).
- `CountryRepositoryImpl(json, dispatchers, readJson: suspend () -> String?)` in commonMain;
  Android: `{ context.convertFileToString("countries.json") }`; iOS: `{ COUNTRIES_JSON }`. Logging
  of a decode failure moves out (returns an empty list, as today).
- `CountriesJsonConstantTest` (androidHostTest): the constant equals the asset byte for byte.

*Alternatives:* composeResources now (pulls Phase 3 forward into a data module); bundling in the
iOS app (untestable in iosTest). Rejected 2 Dec.

### D2. Week counts: shared maths, platform rules
```kotlin
data class WeekRules(val firstDayOfWeek: DayOfWeek, val minimalDaysInFirstWeek: Int)
fun weeksInMonth(date: LocalDate, rules: WeekRules): Int
fun weeksInYear(year: Int, rules: WeekRules): Int
```
- Month: offset = days from the week start to the 1st; the first partial week is week 1 if it has at
  least `minimalDaysInFirstWeek` days of the month, else week 0; the answer is the week of the last
  day.
- Year: week 1 starts on the week start on or before 1 January if that week has at least the
  minimal days in the new year, else the next week start; weeks = (week 1 of next year − week 1 of
  this year) / 7.
- `CalendarWeeksRepositoryImpl(rules: () -> WeekRules, timeZone: () -> TimeZone)` (commonMain);
  Android `Calendar.getInstance().firstDayOfWeek/minimalDaysInFirstWeek`, iOS
  `NSCalendar.currentCalendar.firstWeekday/minimumDaysInFirstWeek` (both read per call).
- `WeekCountEquivalenceTest` (androidHostTest): for every month of 1990–2100 and all 49 rule pairs,
  equal to a `GregorianCalendar` set to those rules; and for seven locales (en_US, en_GB, de_DE,
  fr_FR, ar_SA, ja_JP, hi_IN), the repository equals `Calendar.getInstance(locale)`.

*Alternative:* `NSCalendar.rangeOfUnit` on iOS with a cross-platform contract test: two
implementations. Rejected 2 Dec.

### D3. Device properties on iOS
- `uname()` `machine` ("iPhone15,2"; "arm64" on the simulator) for the device name, "Apple" for the
  brand, `NSProcessInfo.operatingSystemVersion` ("18.1.0") for both OS fields, the bundle's
  `CFBundleShortVersionString` or "" for the app version, `[RegionGuess(NSLocale.currentLocale
  .countryCode, "locale")]` when it's two letters.
- No UIKit, so it also runs in the test binary.

### D4. Koin
- Android `RepositoryModule`: the same three registrations, with the asset reader and Calendar rules.
- iOS `IosRepositoryModule` (core:data iosMain): `Json { ignoreUnknownKeys = true }` (as Android's
  `AppModule`), the three repositories; `iosDataModules` includes it.

## Risks / Trade-offs

- **The week maths differs from Calendar in an edge case** → D2's test covers 1 332 months × 49
  rule pairs and seven real locales.
- **The generated constant gets out of step with the asset** → generated from the asset at build
  time, checked by a JVM test.
- **The constant ships in the Android APK** → nothing on Android references it, so R8 removes it;
  the release build in final verification confirms the APK size stays within a few KB.
- **`uname` on the simulator returns the host architecture** → acceptable (only analytics and About
  use it); the test checks it's not empty.

## Migration Plan

1. core:foundation week maths and the equivalence test; Android `CalendarWeeksRepositoryImpl` on it.
2. Countries constant, shared `CountryRepositoryImpl`, Android unchanged; constant test.
3. iOS: `IosDevicePropertyRepository`, `IosRepositoryModule`, graph test and platform test.
4. Docs; final verification with a phone test (onboarding currency preselection, averages, About).

**Rollback:** revert the commits; nothing stored changes.
