# Proposal: wire-koin-for-ios

## Why

Phase 2 ends with the shared data layer usable on iOS. The code is shared (changes 6–13), but
its Koin wiring is Android-only:
- `DatastoreModule`, `DatabaseModule`, `CoreSettingsModule` and `RepositoryModule` live in
  `androidMain` and mix shared definitions with `Context`, Firebase and Android repositories;
- `DispatcherModule` lives in `core:common` (Android);
- the default categories and accounts are seeded by an Android `Initializer` in `:app`.

iOS can't start a graph, so the smoke app can't call a use case that reads real data.

While reading the modules, a likely defect turned up: `DatastoreModule` and `CoreSettingsModule`
both declare an unnamed `single` of type `DataStore<Preferences>` (the app file and the settings
file). Koin allows overrides by default, so the one loaded last wins, and every store that asks
for `get()` gets the same file. Group 1 confirmed it: all app stores write to
`expense_manager_settings`. Which file really holds users' settings has to be
established before anything is renamed or qualified, or a "fix" could hide every user's settings.

Decisions 1 Dec:
- each layer gets a shared Koin module plus a small platform module; Android's module names stay;
- the iOS graph registers only what iOS can build today; an iOS test resolves an explicit list of
  use cases; the missing repositories arrive in Phase 3/4;
- Swift sees a small facade in `:shared` (start, plus a few plain-value calls); Koin stays hidden;
  suspend functions become Swift `async`; no Flow bridging library yet;
- the smoke app adds an account and an expense through the real use cases and lists the result;
- first, a test pins which DataStore file each store resolves to today.

## What Changes

- **Pin the store files first.** A Robolectric test in `:app` starts Koin with the app's real
  module list (as `KoinInitializer` does) and records which file each store writes to. The
  qualifiers added later must keep exactly that mapping, and the test stays to prove it.
- **Shared Koin modules (commonMain), platform modules (androidMain / iosMain):**
  - `core:data`: `DispatcherModule` moves here from `core:common` (same dispatchers; `IO` on
    iOS through `kotlinx.coroutines.IO`), and `SharedRepositoryModule` holds the ten shared
    repositories. Android's `RepositoryModule` includes it and keeps the Android ones.
  - `core:datastore`: the store classes in commonMain, wired to named DataStore qualifiers; the
    files come from the platform module (Android: the existing `Context` delegates; iOS:
    `createDataStore` under Application Support).
  - `core:settings`: the number-format and date-format stores and repositories in commonMain;
    the settings file and `currentLocaleNumberFormats` from the platform.
  - `core:database`: DAOs in commonMain; the database from the platform (Android: today's
    restore-staging logic; iOS: `createExpenseManagerDatabase()`).
  - Android keeps `DatastoreModule`, `DatabaseModule`, `CoreSettingsModule`, `RepositoryModule`
    and the app's module list, so `KoinInitializer` changes only its import of
    `DispatcherModule`.
- **Default data is shared.** `BASE_CATEGORY_LIST`, `BASE_ACCOUNT_LIST` and the "preload once"
  logic move from `PreloadDatabaseInitializer` to a `PreloadDefaultDataUseCase` in `core:domain`;
  the Android initializer calls it.
- **iOS graph and facade (`:shared`, iosMain):** `SharedApp.start()` starts Koin with the iOS
  modules and runs the preload; `SmokeData` offers `addAccount`, `addExpense` and `summary()`
  with plain values, backed by the real use cases. `:shared` now depends on the data modules.
- **Smoke app:** a second screen adds an account and an expense and lists accounts with
  balances, the transaction and category counts; the data survives a restart. The receipt demo
  stays.
- **Tests:**
  - `:app` (Robolectric): `StoreFilesTest` (the pin) and `AndroidKoinGraphTest` (every store,
    DAO and repository and every use case resolves with the app's modules).
  - `:shared` iosTest: `IosKoinGraphTest` (the iOS use-case list resolves; preload runs once;
    add account and expense, read them back; a second start in the same directory sees the data).
- **Docs:** CLAUDE.md (Koin per layer, qualifiers, what iOS registers) and the roadmap.

**User-visible impact:** none on Android. Settings, data and backups stay where they are (proved
by the pin test and an update test on a phone).

## Capabilities

### New Capabilities
- `dependency-injection`: how the Koin graph is assembled per layer and platform, which stores
  get which file, and what the iOS graph provides.

### Modified Capabilities
- `ios-app`: the smoke app also exercises the data layer through `SharedApp` and `SmokeData`.

- `settings-storage`: the file requirement names the file the stores really use. Group 1's
  `StoreFilesTest` showed that since 1.3.7 (when `CoreSettingsModule` was added) every app store
  writes to `expense_manager_settings`, not `expense_manager_app_data_store` as the spec said.

## Impact

- **core:common:** `DispatcherModule` removed.
- **core:data:** `commonMain/di/` (dispatchers, shared repositories), `androidMain/di/`
  (`RepositoryModule` includes the shared module); build file (Koin in commonMain).
- **core:datastore, core:settings, core:database:** `commonMain/di/` and platform modules; build
  files (Koin in commonMain); `createDataStore` gets an optional directory (tests).
- **core:domain:** `PreloadDefaultDataUseCase` and its registration.
- **app:** `KoinInitializer` import, `PreloadDatabaseInitializer` uses the use case; new tests.
- **shared:** dependencies, `SharedApp`, `SmokeData`, iosTest.
- **iosApp:** a data screen in the smoke app.
- **Docs:** CLAUDE.md and the roadmap.
- **Not in scope:** iOS versions of DateRangeFilter, Locale, Theme, Country, Export (needs
  `ExportText`), Backup, Analytics, Feedback, Share, ImageStorage, DeviceProperty, VersionChecker,
  CalendarWeeks repositories; ViewModels on iOS (Phase 3); merging or renaming DataStore files.

**Rollback:** revert the change's commits on `feature/kmp-migration`. No stored data changes
format or location.
