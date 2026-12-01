# Design: add-ios-koin-wiring

## Context

Koin is assembled per layer on Android (CLAUDE.md, "Dependency injection"): `DatabaseModule`,
`DatastoreModule`, `CoreSettingsModule`, `RepositoryModule`, `AppModule`, `DispatcherModule`,
`UseCaseModule`, plus Activity-scoped and ViewModel modules. Of these only `UseCaseModule`
(core:domain) is in `commonMain`; the rest are `androidMain` or Android-only modules, and they mix
shared bindings (a repository whose class is in `commonMain`) with platform ones (`Context`,
Firebase).

What iOS already has: `createDataStore(fileName)` (core:datastore), `createExpenseManagerDatabase()`
(core:database), `createNumberFormatRepository()` (core:settings), and every repository listed
below with a `commonMain` implementation. What it lacks: one place that builds them once and hands
them to the use cases.

Shared implementations and what they need (all available on iOS once the stores, DAOs and
dispatchers are bound):

| Repository                                            | Needs                                                        |
|-------------------------------------------------------|--------------------------------------------------------------|
| Account, Budget, Category, Debt, RecurringTransaction | its DAO, dispatchers                                         |
| Transaction                                           | Transaction, Account and Category DAOs, dispatchers          |
| Currency                                              | `CurrencyDataStore`, dispatchers, `NumberFormatRepository`   |
| ReminderTime                                          | `ReminderTimeDataStore`, `DeviceLocalDataStore`, dispatchers |
| Settings                                              | `SettingsDataStore`, dispatchers                             |
| TransactionListFilter                                 | `TransactionListFilterDataStore`, dispatchers                |

Use cases that need a repository with no iOS implementation yet: the 8 period-filter use cases and
everything built on `GetTransactionWithFilterUseCase` (`DateRangeFilterRepository`), the theme and
language use cases, `ExportFileUseCase`, and `GetAverageDataUseCase` / `PreselectCountryCurrencyUseCase`
/ `GetCountriesUseCase` until this change adds their three small repositories.

## Goals / Non-goals

Goals: one Koin graph on iOS that gives every shared repository and use case that can work today;
Android's graph unchanged in content; a test that fails when an iOS binding is missing; Swift can
start it and read and write real data.

Non-goals: the period filter (change 15); theme, language and string resources (Phase 3);
ViewModels or Compose on iOS (Phase 3); notifications, backup files, export files, sharing,
analytics (Phase 4); first-launch data seeding on iOS (the Android `PreloadDatabaseInitializer`
moves to shared code with onboarding in Phase 3).

## Decisions

### D1. Shared bindings live once, in `commonMain`, and Android includes them

`SharedRepositoryModule` (core:data), `DaoModule` (core:database) and `SettingsStoreModule`
(core:settings) are written once in `commonMain`. Android's existing modules `includes(...)` them
and drop their own copies of those definitions; iOS lists them next to its platform modules.

`Json` moves from Android's `AppModule` into `SharedRepositoryModule` (same configuration,
`ignoreUnknownKeys = true`); `AppModule` keeps only Firebase. Each definition exists in exactly one
module, so Koin never sees a duplicate.

Alternatives:
- *Copy the bindings into iOS modules* — no Android edit, but two lists of the same constructors
  drift (today's `CurrencyRepositoryImpl` gained a `NumberFormatRepository` argument; an iOS copy
  would have missed it). Lost.
- *Move all of Android's Koin into `commonMain` with `expect`/`actual`* — larger, touches
  Activity scope and Firebase for no iOS gain now. Lost.

### D2. iOS platform modules per layer, each owning its files

| Module (iosMain) | Provides |
|---|---|
| core:datastore `IosDatastoreModule` | `DataStore<Preferences>` for `expense_manager_app_data_store` (the 8 backed-up stores) and a separately named binding for `expense_manager_device_local` (`DeviceLocalDataStore`, `AutoBackupDataStore`) |
| core:settings `IosSettingsModule` | `DataStore` for `expense_manager_settings`, `LocaleNumberFormats` (`NSNumberFormatter`, current locale per call) |
| core:database `IosDatabaseModule` | `ExpenseManagerDatabase` from `createExpenseManagerDatabase()` |
| core:data `IosDataModule` | `AppCoroutineDispatchers`, `CalendarWeeksRepository`, `DevicePropertyRepository`, `CountryRepository` |

The device-local DataStore is bound by name (`named("deviceLocal")`) and its two stores are
built with `get(named(...))`, so the backed-up file can never be picked up by type — the same rule
Android follows by constructing them directly.

`createNumberFormatRepository()` is removed: it created its own DataStore for
`expense_manager_settings`, and DataStore allows one instance per file per process (a second throws
on first write). Its only caller is the iOS test, which uses Koin or builds the pieces itself.

Alternatives:
- *One big iOS module in `:shared`* — simpler to read, but `:shared` would then know every
  layer's files and classes, against its "entry points only" rule. Lost.

### D3. iOS dispatchers

`AppCoroutineDispatchers(main = Dispatchers.Main, io = Dispatchers.IO, computation =
Dispatchers.Default)`: the same three roles as Android. kotlinx-coroutines provides `Main` (the
main queue) and `IO` on Kotlin/Native; Room and DataStore already run on `IO` there.

### D4. The three small iOS repositories

- **`IosCalendarWeeksRepository`**: `NSCalendar.currentCalendar` `rangeOfUnit` for week-of-month
  in month and week-of-year in year at the instant, which follows the region's first weekday and
  minimum days, as `java.util.Calendar.getInstance()` does on Android. A contract test pins both to
  the same values for fixed regions (`en_US`, `de_DE`, `ar_SA`), with the calendar injectable.
- **`IosDevicePropertyRepository`**: device name and model from `UIDevice`, OS version from
  `UIDevice.systemVersion`, app version from `NSBundle` (`CFBundleShortVersionString`). Region
  guesses: only `NSLocale.currentLocale.countryCode` with source `locale` — iOS has no SIM or
  network country API without CoreTelephony's deprecated carrier calls (which return `--` since
  iOS 16).
- **`IosCountryRepository`**: decodes the same countries JSON with the shared `decodeCountries`
  and DTOs, from a generated constant (D5).

### D5. countries.json on iOS: compiled in from the same file

A Gradle task (`generateCountriesJson`) reads `core/data/src/androidMain/assets/countries.json`
and writes a `commonMain` Kotlin file with the text split into string chunks under 32 KB (JVM
constant limit) joined at first use. Android keeps reading its asset (unchanged); iOS uses the
constant. A test checks the constant equals the file.

Alternatives:
- *Bundle the file in the iOS app via XcodeGen* — no generated code, but `iosTest` has no app
  bundle, so the repository couldn't be tested, and the file path couples the Xcode project to
  core:data. Lost.
- *Compose Multiplatform resources* — arrives in Phase 3; not worth pulling in for one file. Lost
  (revisit then).

### D6. One Swift entry point, called once

`:shared` (iosMain) exposes `fun initKoin()` (Swift: `KoinIosKt.doInitKoin()`), which starts Koin
with `iosModules` and is safe to call twice (the second call does nothing). `iosModules` is the
public list, so tests start exactly what the app starts.

For the smoke app, `Accounts` exposes `suspend fun list(): List<AccountSummary>` and
`suspend fun add(name: String): Boolean`, delegating to `GetAllAccountsUseCase` and
`AddAccountUseCase` (`list()` reads the first value of the accounts flow; `AccountSummary` holds id, name, type name, balance as `Double`). Swift calls
them with `async`. Plain values only (ios-app spec).

Alternatives:
- *Koin's `KoinComponent` used directly from Swift* — generics don't cross into Swift well. Lost.

### D7. The graph check

`IosKoinGraphTest` (`:shared` iosTest) starts Koin with `iosModules`, pointing the database and
DataStores at a temporary folder (`IosStoragePaths` override, defaulting to Application Support),
then:
- resolves every class in `availableOnIos` (all shared repositories, the three new ones, and each
  use case iOS should have) — any `NoDefinitionFoundException` fails the test with the class name;
- for each class in `notYetOnIos` (with its owner: "change 15", "Phase 3", "Phase 4"), asserts
  that resolving it fails — so when change 15 lands, the test tells you to move entries across;
- adds an account through `Accounts.add`, restarts Koin on the same folder and reads it back.

Koin's `verify()` is JVM-only (reflection), so the iOS check resolves for real; that also proves
the files open on the simulator.

## Risks / Trade-offs

- Moving definitions changes Android's graph by accident (a binding lost or doubled) →
  `RepositoryModule`, `DatabaseModule` and `CoreSettingsModule` keep their names and are still
  loaded by `KoinInitializer`; a JVM test (`AndroidKoinGraphTest`, core:data androidHostTest,
  Robolectric) runs Koin's `verify()` on the Android data-layer modules; plus the phone smoke test.
- Two DataStore instances for one file (crash on write) → each file is created in exactly one
  `single`; the graph test writes through every store once.
- `Dispatchers.Main` on iOS needs a running main queue; tests run off it → repositories use
  `io`/`computation` for their work, and the graph test doesn't touch `main`.
- Calendar weeks differ between `java.util.Calendar` and `NSCalendar` for some region →
  contract test on fixed regions on both; any difference is a test failure to look at, not a
  silent change (Android's implementation is unchanged either way).
- The generated countries constant goes stale → it's generated from the asset at build time, and
  the equality test fails if not.

## Migration and rollback

No stored data changes on either platform: the same file names, keys and database. Android
users notice nothing. Rollback is reverting this change's commits; Android's modules go back to
declaring their own bindings.

## Open questions

None. (Theme and language on iOS are decided for Phase 3: their models carry Android resource
ids, which `composeResources` replaces.)
