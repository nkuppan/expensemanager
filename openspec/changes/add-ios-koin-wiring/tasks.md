# Tasks: add-ios-koin-wiring

## 1. Shared bindings in commonMain, Android includes them (design D1)

- [ ] 1.1 core:database `commonMain`: `DaoModule` (six DAOs from `ExpenseManagerDatabase`); Koin core in `commonMain`; Android `DatabaseModule` includes `DaoModule` and drops its DAO lines
- [ ] 1.2 core:settings `commonMain`: `SettingsStoreModule` (number format and date/time format stores and repositories, `NumberFormatRepositoryImpl` given `LocaleNumberFormats` from the platform); Android `CoreSettingsModule` keeps the DataStore delegate and `LocaleNumberFormats`, includes `SettingsStoreModule`
- [ ] 1.3 core:data `commonMain`: `SharedRepositoryModule` (the ten shared repositories + `Json`); Koin core in `commonMain`; Android `RepositoryModule` includes it and drops those lines; `AppModule` keeps Firebase only
- [ ] 1.4 `AndroidKoinGraphTest` (core:data androidHostTest, Robolectric, koin-test `verify()`) over `DatabaseModule`, `DatastoreModule`, `CoreSettingsModule`, `RepositoryModule`, `AppModule`, `DispatcherModule`, `UseCaseModule`, with Android types (`Context`, Firebase) as extra types
- [ ] 1.5 Verify: `./gradlew assembleDebug test spotlessCheck > build-log.txt 2>&1` is green

## 2. iOS platform modules (design D2, D3)

- [ ] 2.1 core:datastore: `createDataStore(fileName, directory)` with Application Support as the default directory; iosMain `IosDatastoreModule` (main file by type, device-local file `named("deviceLocal")`, the nine stores)
- [ ] 2.2 core:settings iosMain `IosSettingsModule` (`expense_manager_settings` DataStore, `NSLocaleNumberFormats` per call); remove `createNumberFormatRepository()`; update its test
- [ ] 2.3 core:database iosMain `IosDatabaseModule` (`createExpenseManagerDatabase(directory)`)
- [ ] 2.4 core:data iosMain `IosDataModule` (`AppCoroutineDispatchers` Main/IO/Default)
- [ ] 2.5 Verify: `./gradlew :core:datastore:allTests :core:settings:allTests :core:database:allTests :core:data:allTests > build-log.txt 2>&1` is green

## 3. Small iOS repositories (design D4, D5)

- [ ] 3.1 `generateCountriesJson` task (core:data): asset → `commonMain` constant in <32 KB chunks; wired before compilation like `generateMigrationSqlGolden`; `CountriesJsonTest` checks constant == asset
- [ ] 3.2 iosMain `IosCountryRepository` (shared `decodeCountries`), `IosDevicePropertyRepository` (UIDevice, NSBundle, NSLocale region), `IosCalendarWeeksRepository` (NSCalendar, injectable calendar); bound in `IosDataModule`
- [ ] 3.3 `CalendarWeeksContractTest`: record weeks-in-month and weeks-in-year for fixed instants and regions (`en_US`, `de_DE`, `ar_SA`) with the Android implementation (androidHostTest), assert the same values on iOS (iosTest)
- [ ] 3.4 Verify: `./gradlew :core:data:allTests > build-log.txt 2>&1` is green on the Android host and `iosSimulatorArm64`

## 4. Entry point and graph check (design D6, D7)

- [ ] 4.1 `:shared` depends on core:data, core:database, core:datastore, core:settings; iosMain `iosModules`, `initKoin()` (idempotent), `IosStoragePaths` (folder override for tests); `Accounts.list()` / `Accounts.add(name)` with `AccountSummary`
- [ ] 4.2 `IosKoinGraphTest`: `availableOnIos` resolves; each `notYetOnIos` entry (with owner) fails to resolve; one write/read per store; account survives a Koin restart on the same folder; second `initKoin()` is a no-op
- [ ] 4.3 Verify: `./gradlew :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` is green

## 5. Smoke app and docs

- [ ] 5.1 `iosApp`: call `initKoin()` in the `App` init; Accounts section (text field, Add, list from `Accounts.list()` refreshed after add)
- [ ] 5.2 CLAUDE.md (Koin: shared bindings in `commonMain`, iOS platform modules, `iosModules`, the graph tests, one DataStore per file); KMP roadmap doc (change 14 status, decisions of 30 Nov)
- [ ] 5.3 Verify: `cd iosApp && xcodegen && xcodebuild -project ExpenseManagerSmoke.xcodeproj -scheme ExpenseManagerSmoke -destination 'generic/platform=iOS Simulator' build > ../build-log.txt 2>&1` reports `BUILD SUCCEEDED`

## 6. Final verification

- [ ] 6.1 `./gradlew assembleDebug test lintDebug spotlessCheck > build-log.txt 2>&1` is green
- [ ] 6.2 `./gradlew :core:foundation:allTests :core:model:allTests :core:repository:allTests :core:domain:allTests :core:datastore:allTests :core:database:allTests :core:settings:allTests :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 >> build-log.txt 2>&1` is green
- [ ] 6.3 Phone smoke test (Android, installed over the current build): accounts, categories, a transaction, budgets, settings (number, date and time format), backup and restore all work and data is kept
- [ ] 6.4 Simulator: add two accounts in the smoke app, quit, relaunch: both listed; the receipt sample still parses
