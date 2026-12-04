# Proposal: add-ios-platform-repositories

## Why

After change 15, 12 use cases still don't resolve on iOS. Three small repositories block the ones
core v1 needs (decided 30 Nov: onboarding picks the country's currency) and the averages:
- `CountryRepository`: reads `countries.json` from Android assets (`Context`);
- `CalendarWeeksRepository`: weeks in a month/year from `java.util.Calendar` (the locale's first
  day of the week and minimal days in the first week), for `GetAverageDataUseCase`;
- `DevicePropertyRepository`: device and app details and the region guess (SIM, network, region
  setting) for `PreselectCountryCurrencyUseCase` and About.

Decisions 2 Dec:
- `countries.json` reaches iOS as a Kotlin constant compiled from the same file;
- week counts are shared Kotlin given the platform's week rules (first weekday, minimal days),
  pinned to `java.util.Calendar`;
- on iOS the region guess comes only from the region setting (no SIM/network API since iOS 16).

## What Changes

- **Countries.** `CountryRepositoryImpl` moves to core:data commonMain and takes the JSON text from
  a function: Android passes today's asset reader (unchanged), iOS the generated constant. A
  Gradle task (`generateCountriesJson`) writes `COUNTRIES_JSON` into a generated commonMain source
  folder in chunks below the JVM constant limit; R8 drops it from the Android release because
  Android doesn't use it. A JVM test checks the constant equals the asset.
- **Week counts.** `weeksInMonth(date, rules)` and `weeksInYear(year, rules)` in core:foundation
  (`WeekRules(firstDayOfWeek, minimalDaysInFirstWeek)`); `CalendarWeeksRepositoryImpl` (core:data
  commonMain) uses them with the device's zone and the platform's rules: Android
  `Calendar.getInstance()`, iOS `NSCalendar.currentCalendar`. `WeekCountEquivalenceTest` (JVM)
  compares them with `java.util.Calendar.getActualMaximum` for every month of 1990–2100 under all
  49 rule combinations and seven locales.
- **Device properties on iOS.** `IosDevicePropertyRepository` (core:data iosMain): device model
  (`uname` machine), "Apple", OS version (`NSProcessInfo`), app version (`NSBundle`
  `CFBundleShortVersionString`, empty when missing), region from `NSLocale` with source `locale`.
  Foundation and POSIX only, no UIKit. Android unchanged.
- **Koin.** Android: `RepositoryModule` passes the asset reader and the Calendar rules.
  iOS: a new `IosRepositoryModule` (core:data iosMain) with the three repositories and `Json`,
  added to `iosDataModules`.
- **Tests on iOS.** `IosKoinGraphTest` adds `GetCountriesUseCase`, `PreselectCountryCurrencyUseCase`,
  `GetAverageDataUseCase` and the three repositories; it checks the 245 countries with a currency decode (the file's 246 minus Gambia) and that a
  region of "IN" preselects INR. `IosPlatformRepositoriesTest` checks the device details are filled
  and the week counts agree with `NSCalendar` for fixed regions.
- **Docs:** CLAUDE.md and the roadmap.

**User-visible impact:** none. Android reads the same file, uses the same rules and gives the same
numbers; iOS has no screens yet.

## Capabilities

### New Capabilities
- `platform-repositories`: countries, week counts and device properties, what's shared and what
  each platform supplies.

### Modified Capabilities
None.

## Impact

- **core:foundation:** `WeekRules`, `weeksInMonth`, `weeksInYear`, tests.
- **core:data:** `CountryRepositoryImpl` and `CalendarWeeksRepositoryImpl` to commonMain; the
  generated constant and its task; Android `RepositoryModule`; iosMain `IosDevicePropertyRepository`,
  `IosRepositoryModule`; tests in commonTest, androidHostTest, iosTest.
- **shared:** `iosDataModules`, `IosKoinGraphTest`.
- **Docs:** CLAUDE.md, roadmap.
- **Not in scope:** theme, locale and export on iOS (Phase 3, with composeResources); the About
  screen on iOS.

**Rollback:** revert the commits; nothing stored changes, so a release with this change can be
rolled back without data loss.
