# Tasks: wire-koin-for-ios

## 1. Pin the store files (design D1)

- [x] 1.1 `:app` Robolectric `StoreFilesTest`: start Koin with `KoinInitializer`'s module list; for every store (Theme, Locale, Currency, ReminderTime, Settings, DateRange, Feedback, TransactionListFilter, DeviceLocal, AutoBackup, NumberFormatSettings, DateTimeFormatSettings) write a marker through its DataStore and print which file under `files/datastore/` changed
- [x] 1.2 Verify: `./gradlew :app:testDebugUnitTest --tests "*StoreFilesTest*" > build-log.txt 2>&1`; record the printed mapping as the test's expectation (and amend the proposal with a `settings-storage` delta if it differs from that spec)

## 2. Shared modules for dispatchers, stores, settings and database (design D2–D4)

- [x] 2.1 Koin (`koin-core` + BOM) in commonMain of core:datastore, core:settings, core:database, core:data
- [x] 2.2 core:data commonMain `DispatcherModule` (Main, IO, Default); removed from core:common; `KoinInitializer` import updated
- [x] 2.3 core:datastore: qualifiers `AppStore`, `SettingsStore`, `DeviceLocalStore`; commonMain `DatastoreModule` (stores with explicit qualifiers) including `platformDatastoreModule` (androidMain: the settings and device-local `Context` delegates, the settings one moved from core:settings; `AppStore` bound to the `SettingsStore` instance as group 1 recorded; iosMain: `createDataStore` for the same two files); `createDataStore` takes an optional directory
- [x] 2.4 core:settings: commonMain `CoreSettingsModule` (stores on `SettingsStore`, repositories) with a platform part for `currentLocaleNumberFormats`
- [x] 2.5 core:database: commonMain `DatabaseModule` (DAOs) including `platformDatabaseModule` (androidMain: today's restore-staging builder; iosMain: `createExpenseManagerDatabase`)
- [x] 2.6 `:app` `AndroidKoinGraphTest` (Robolectric): every store, DAO, repository and use case resolves with the app's modules; `StoreFilesTest` still green
- [x] 2.7 Verify: `./gradlew :app:testDebugUnitTest test assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 3. Shared repositories and default data (design D2, D5)

- [x] 3.1 core:data commonMain `SharedRepositoryModule` (the ten shared repositories); `RepositoryModule` (androidMain) includes it and keeps the Android ones
- [x] 3.2 core:domain `PreloadDefaultDataUseCase` with `BASE_CATEGORY_LIST` / `BASE_ACCOUNT_LIST` (same ids, names, icons, colours, default keys); registered in the settings use-case module; `PreloadDatabaseInitializer` calls it
- [x] 3.3 `PreloadDefaultDataUseCaseTest` (androidHostTest, mocks, like the other domain tests): seeds 11 + 3 once, sets the flag, skips when already preloaded
- [x] 3.4 Verify: `./gradlew :app:testDebugUnitTest test assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 4. iOS graph and facade (design D6, D7)

- [x] 4.1 `:shared` depends on core:data, core:database, core:datastore, core:settings, core:foundation, Koin; `-lsqlite3` for its binaries
- [x] 4.2 iosMain: `IosDataModules`, `SharedApp.start()` / `start(directory)`, `SmokeData` (`addAccount`, `addExpense`, `summary`) and `SmokeSummary` / `SmokeAccount` (plain values)
- [x] 4.3 iosTest `IosKoinGraphTest`: the listed use cases resolve; preload once across two starts; add account and expense, stop, start again, summary matches; Koin stopped and a fresh temp directory per test
- [x] 4.4 Verify: `./gradlew :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` is green

## 5. Smoke app (ios-app)

- [x] 5.1 SwiftUI: start `SharedApp` at launch; a "Data" tab with name/amount fields, "Add account", "Add expense" (first account the user picks), and the list of accounts with balances and the counts; the receipt tab unchanged
- [x] 5.2 Verify: `cd iosApp && xcodegen && xcodebuild -project ExpenseManagerSmoke.xcodeproj -scheme ExpenseManagerSmoke -destination 'generic/platform=iOS Simulator' build > ../build-log.txt 2>&1`; on a simulator: fresh install shows Cash, Card-xxx, Bank Account and 11 categories; add Wallet 100 and an expense of 25; relaunch; Wallet shows 75.00 and 1 transaction

## 6. Docs

- [x] 6.1 CLAUDE.md: Koin per layer (shared + platform modules), store qualifiers and the file mapping, what the iOS graph registers and how to add a use case to it, `SharedApp`/`SmokeData`
- [x] 6.2 Update `claude/kmp-migration-roadmap.md` (Phase 2 complete when archived; the list of repositories iOS still needs)

## 7. Final verification

- [x] 7.1 Full Android build: `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 7.2 Release build (R8): `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds
- [x] 7.3 iOS: `allTests` for every shared module passes, and the smoke app builds
- [x] 7.4 Smoke test on an Android device: with the previous build, change theme, currency, number format and a date range and add a transaction; install this build over it; everything is kept; a fresh install (clear data) seeds the default categories and accounts once; backup and restore still work
- [x] 7.5 `openspec validate wire-koin-for-ios --strict` passes; then archive the change
