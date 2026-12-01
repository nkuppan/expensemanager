# Proposal: add-ios-koin-wiring

## Why

Phases 1 and 2 made the logic and data layers shared: use cases, repositories, the Room
database, the settings stores, backups and exports all compile and are tested on iOS. But nothing
on iOS can *use* them together yet. Every Koin module that builds the object graph (database,
DAOs, DataStores, repositories, dispatchers) is in `androidMain`, so the iOS app has no way to get
a working `AddAccountUseCase` or `GetAllAccountsUseCase`; tests build each piece by hand.

Decisions 30 Nov:
- iOS is the priority; the first App Store release is a **core v1** (onboarding, Home, add/edit,
  list and search, accounts, categories, budgets, settings, backup/restore, reminders); widget,
  receipt OCR, debts and analysis charts come in updates.
- Android gets small fixes only while this runs.
- The remaining Phase 2 work is cut in **two changes**: this one wires Koin on iOS for everything
  already shared and adds iOS versions of the small platform repositories; change 15
  (`make-date-range-filter-multiplatform`) ports the period filter, which 8 use cases (including
  the shared transaction query) depend on and which today builds display text with Android date
  code.

## What Changes

- **Shared bindings move to `commonMain`, used by both platforms.**
  - core:data: `SharedRepositoryModule` binds the 10 repositories that already have shared
    implementations (accounts, budgets, categories, currency, debts, recurring, reminder time,
    settings, transactions, transaction-list filter) plus `Json`. Android's
    `RepositoryModule` includes it instead of declaring them itself (same classes, same
    arguments).
  - core:database: `DaoModule` (the six DAOs from the database). Android's `DatabaseModule`
    includes it.
  - core:settings: `SettingsStoreModule` (the number format and date/time format stores and
    repositories, given the settings `DataStore`). Android's `CoreSettingsModule` includes it.
- **iOS platform modules (`iosMain`)**, one per layer, owning the files:
  - core:datastore `IosDatastoreModule`: one `DataStore` per file through `createDataStore`, with
    Android's file names (`expense_manager_app_data_store`, `expense_manager_device_local`) and
    the 9 stores;
  - core:settings `IosSettingsModule`: the `expense_manager_settings` DataStore and the
    `NSNumberFormatter`-based number formatter; `createNumberFormatRepository()` is removed (it
    opened its own DataStore, and a second instance for the same file is an error);
  - core:database `IosDatabaseModule`: `createExpenseManagerDatabase()`;
  - core:data `IosDataModule`: `AppCoroutineDispatchers` (Main, IO, Default) and iOS
    implementations of `CalendarWeeksRepository` (NSCalendar), `DevicePropertyRepository`
    (UIDevice, NSBundle, NSLocale region) and `CountryRepository` (the same countries.json, compiled
    in).
- **One iOS entry point in `:shared`:** `initKoin()` starts Koin with the module list
  (`iosModules`), callable from Swift once at launch; `Accounts` gives Swift `list()` and
  `add(name)` over the real use cases, with plain values.
- **The smoke app** calls `initKoin()` at launch and gets an "Accounts" section: add an account by
  name, see the list read back from the database, and it survives relaunching the app.
- **A graph check on iOS** (`IosKoinGraphTest`, iosTest): starts Koin with `iosModules` in a
  temporary folder and resolves every repository and use case that iOS is meant to have; a
  second list names what is deliberately not on iOS yet, so a missing binding is a test failure,
  not a launch crash.
- `countries.json` stays in core:data's Android assets (Android unchanged); a build task compiles
  the same file into `commonMain` as a Kotlin constant for iOS (the pattern of the golden SQL and
  backup fixtures).

Not on iOS after this change (listed in the graph check, each with its owner):
- the period filter and everything on it: `DateRangeFilterRepository`, the 8 date-range use
  cases, `GetTransactionWithFilterUseCase` and what builds on it → change 15;
- `ThemeRepository` and `LocaleRepository` (their models carry Android string resource ids) →
  Phase 3, with `composeResources`;
- `ExportRepository`, backup files, sharing, analytics, feedback, image storage, notifications
  → Phase 4.

## User-visible impact

None on Android: the same objects are created with the same arguments; only where the Koin
definitions are written changes. On iOS, the smoke app gains the Accounts section (developer-only
app, not released).

## Impact

- `core:data`: commonMain `SharedRepositoryModule`; Android `RepositoryModule` includes it;
  iosMain `IosDataModule`, `IosCalendarWeeksRepository`, `IosDevicePropertyRepository`,
  `IosCountryRepository`; generated `CountriesJson` constant; Koin core in commonMain.
- `core:database`: commonMain `DaoModule`; Android `DatabaseModule` includes it; iosMain
  `IosDatabaseModule`; Koin core in commonMain.
- `core:datastore`: iosMain `IosDatastoreModule`; Koin core in iosMain.
- `core:settings`: commonMain `SettingsStoreModule`; Android `CoreSettingsModule` includes it;
  iosMain `IosSettingsModule`; `createNumberFormatRepository()` removed.
- `shared`: `initKoin()`, `iosModules`, `Accounts`; depends on core:data, core:database,
  core:datastore, core:settings; `IosKoinGraphTest`.
- `iosApp/`: `initKoin()` at launch; Accounts section.
- CI `shared-ios`: unchanged command list (`:shared:allTests` already runs).
- CLAUDE.md, the KMP roadmap doc.

## Rollback

Revert this change's commits. Android's Koin modules return to declaring their own bindings;
nothing stored on either platform changes.
