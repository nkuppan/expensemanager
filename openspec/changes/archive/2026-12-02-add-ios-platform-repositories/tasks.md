# Tasks: add-ios-platform-repositories

## 1. Week counts (design D2)

- [x] 1.1 core:foundation `WeekRules`, `weeksInMonth`, `weeksInYear` (commonMain) and `WeekCountTest` (commonTest: known months and years for Sunday/1 and Monday/4 rules)
- [x] 1.2 `CalendarWeeksRepositoryImpl` to core:data commonMain with `rules` and `timeZone`; Android registration passes `Calendar.getInstance()`'s rules
- [x] 1.3 `WeekCountEquivalenceTest` (androidHostTest): every month of 1990–2100 × 49 rule pairs against `GregorianCalendar`; seven locales against `Calendar.getInstance(locale)`
- [x] 1.4 Verify: `./gradlew :core:foundation:allTests :core:data:testAndroidHostTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 2. Countries (design D1)

- [x] 2.1 `generateCountriesJson` task and generated commonMain folder (`COUNTRIES_JSON`, chunks ≤ 8 000 characters); lint tasks depend on it
- [x] 2.2 `CountryRepositoryImpl(json, dispatchers, readJson)` to commonMain; Android registration with the asset reader
- [x] 2.3 `CountriesJsonConstantTest` (androidHostTest); existing `CountriesJsonTest` still green
- [x] 2.4 Verify: `./gradlew :core:data:testAndroidHostTest assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green

## 3. iOS (design D3, D4)

- [x] 3.1 `IosDevicePropertyRepository` (core:data iosMain; Foundation and POSIX only)
- [x] 3.2 `IosRepositoryModule` (Json, countries from the constant, week counts with `NSCalendar` rules, device properties); added to `iosDataModules`
- [x] 3.3 `IosPlatformRepositoriesTest` (core:data iosTest): device details filled, region source `locale`; week counts equal `NSCalendar.rangeOfUnit` for en_US, de_DE and ar_SA calendars over two years
- [x] 3.4 `IosKoinGraphTest`: the three repositories and `GetCountriesUseCase`, `PreselectCountryCurrencyUseCase`, `GetAverageDataUseCase` must resolve; 245 countries (246 in the file, Gambia has no currency); region "IN" preselects INR
- [x] 3.5 Verify: `./gradlew :core:foundation:allTests :core:data:allTests :shared:allTests > build-log.txt 2>&1` is green

## 4. Docs

- [x] 4.1 CLAUDE.md (countries constant, week maths, iOS repositories); roadmap

## 5. Final verification

- [x] 5.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 5.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; the release bundle size is within a few KB of the previous one
- [x] 5.3 iOS: `allTests` for every shared module passes
- [x] 5.4 Phone test: a fresh install preselects the currency for your region in onboarding; the country list shows; Analysis averages show the same values as the previous build; About shows the app version
- [x] 5.5 `openspec validate add-ios-platform-repositories --strict` passes; then archive the change
