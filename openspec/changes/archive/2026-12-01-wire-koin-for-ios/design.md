# Design: wire-koin-for-ios

## Context

- **App start (Android):** Jetpack App Startup runs `KoinInitializer` (`startKoin` with `AppModule,
  ActivityModule, DispatcherModule, DatastoreModule, RepositoryModule, UseCaseModule,
  DatabaseModule, NavigationModule, ViewModelModule, NotificationModule, AnalyticsModule`), then
  `PreloadDatabaseInitializer` (seeds 11 categories and 3 accounts once, flagged in
  `SettingsDataStore`). `ViewModelModule` includes `CoreSettingsModule`.
- **DataStore definitions:** `DatastoreModule` has `single { androidContext().dataStore }`
  (`expense_manager_app_data_store`) and builds the device-local file directly for
  `DeviceLocalDataStore` and `AutoBackupDataStore`. `CoreSettingsModule` has
  `single { androidContext().expenseManagerSettingsDataStore }` (`expense_manager_settings`).
  Both are unnamed `DataStore<Preferences>`; the stores use `get()`. Koin 4 allows overriding by
  default, so the later definition replaces the earlier one for every `get()` (if the load order
  is as it reads, the settings file). Both files are in the backup rules.
- **Shared already:** use-case modules (`core:domain`), the ten repositories in `core:data`
  commonMain, all store classes, the database and DAOs; iOS factories `createDataStore(fileName)`,
  `createExpenseManagerDatabase(directory)`, `createNumberFormatRepository()` (which builds its own
  settings DataStore, and so can't be used inside a graph that also owns that file).
- **Android-only repositories** used by shared use cases: `DateRangeFilterRepository` (8 use
  cases), `LocaleRepository`, `ThemeRepository`, `CountryRepository`, `CalendarWeeksRepository`,
  `DevicePropertyRepository`, `ExportRepository`, and the platform services.

## Goals / Non-Goals

**Goals:**
- One set of shared Koin definitions, used by Android and iOS.
- Android resolves exactly what it resolves today, with every store on the same file as today.
- iOS starts a graph, seeds the default data and runs the account, category, transaction,
  budget, debt and settings use cases against a real database and real stores.

**Non-Goals:**
- iOS implementations of the Android-only repositories; ViewModels on iOS.
- Changing which file any store uses, or merging files.
- Flow bridging to Swift.

## Decisions

### D1. Pin the store files before touching the definitions
`StoreFilesTest` (`:app`, Robolectric) starts Koin with the same module list as
`KoinInitializer` (Firebase singletons are lazy and never resolved), resolves every
store, writes one marker key through each, and records which file under `files/datastore/`
changed. The expected mapping is written into the test after the first run (the run prints it),
and from then on the test asserts it. If it shows the override, the qualifiers in D3 reproduce it
on purpose, CLAUDE.md says so, and whether to merge the files later is a separate decision for
the developer.

*Alternative:* read the load order and reason about it. That's how the issue was found, but a
wrong guess loses users' settings. Rejected (1 Dec).

### D2. One shared module and one platform module per layer
```kotlin
// commonMain of each layer
val DatastoreModule = module { includes(platformDatastoreModule); single { ThemeDataStore(get(AppStore)) } ... }
internal expect val platformDatastoreModule: Module   // androidMain: Context files; iosMain: createDataStore
```
- Same pattern for `CoreSettingsModule` (settings file, `currentLocaleNumberFormats`) and
  `DatabaseModule` (the database; DAOs shared).
- `core:data`: `DispatcherModule` and `SharedRepositoryModule` in commonMain;
  `RepositoryModule` (androidMain) = `includes(SharedRepositoryModule)` + Android repositories.
- Android keeps every module name and the app's module list; only `DispatcherModule`'s package
  changes (`core.data.di`), so `KoinInitializer`'s import changes.
- iOS: `IosDataModules` in `:shared` = `DispatcherModule, DatastoreModule, CoreSettingsModule,
  DatabaseModule, SharedRepositoryModule, UseCaseModule`, plus `Json`.

*Alternative:* a separate iOS graph in `:shared` repeating the definitions. Two copies to keep in
step. Rejected (1 Dec).

### D3. Named DataStore qualifiers
- `core:datastore` commonMain defines the qualifiers `AppStore`, `SettingsStore` and
  `DeviceLocalStore`. Every store is built with an explicit qualifier, never `get()` by type.
- **Recorded mapping (group 1, 1 Dec):** all eight app stores and both format stores write to
  `expense_manager_settings`; `DeviceLocalDataStore` and `AutoBackupDataStore` to
  `expense_manager_device_local`; nothing writes `expense_manager_app_data_store` (not since
  1.3.7). No two stores share a key name (61 keys, no duplicates), so sharing the file is safe.
- So `AppStore` resolves to the same instance as `SettingsStore` (one DataStore per file), and the
  code says why. All DataStore files move into `core:datastore`'s platform module (the settings
  file's `Context` delegate moves there from core:settings, with the same file name);
  `core:settings` only asks for `SettingsStore`. core:settings already depends on core:datastore,
  so nothing new points the other way.
- **iOS** uses the same mapping (one `expense_manager_settings` file under Application
  Support/datastore, one device-local file), so both platforms behave alike and a later decision to
  split or merge files applies to both.
- No shared module defines an unqualified `DataStore<Preferences>` any more.
- Whether to move the stores back to separate files is out of scope (a data migration, and
  settings lost by users who updated across 1.3.7 can't be recovered from it).

### D4. Dispatchers in core:data
`AppCoroutineDispatchers(main = Dispatchers.Main, io = Dispatchers.IO, computation =
Dispatchers.Default)` in core:data commonMain (`kotlinx.coroutines.IO` for native). core:foundation
stays free of Koin. `core:common`'s `DispatcherModule` is removed.

### D5. Default data is a use case
`PreloadDefaultDataUseCase` (core:domain) owns `BASE_CATEGORY_LIST`/`BASE_ACCOUNT_LIST` and the
"only once" check; it runs with the existing Get/SetPreloadStatus, AddCategory and AddAccount use
cases. Timestamps are taken when it runs (before: when the list was first read, a moment earlier
in the same start-up). The Android initializer calls it with the same scope as today.

### D6. The iOS graph and the Swift facade
```kotlin
object SharedApp {
    fun start()                                 // Application Support; idempotent
    internal fun start(directory: String)       // tests
}
class SmokeData : KoinComponent {
    suspend fun addAccount(name: String, openingBalance: Double): String   // id
    suspend fun addExpense(accountId: String, amount: Double, note: String): Boolean
    suspend fun summary(): SmokeSummary          // accounts (id, name, balance), counts
}
```
- Plain values only (ios-app requirement); suspend functions appear in Swift as `async`.
- `SharedApp.start` starts Koin once, then runs `PreloadDefaultDataUseCase` (awaited, so the
  first screen sees the categories).
- `createDataStore` and the database factory take the directory, so tests run in a fresh temp
  folder and stop Koin after each test (DataStore allows one instance per file).

*Alternatives:* SKIE (another compiler plugin tied to Kotlin 2.4.21), exposing Koin to Swift.
Rejected (1 Dec); Phase 3's UI is Compose, so Swift needs little.

### D7. What iOS registers, and how that's checked
- iOS registers the shared definitions only. Use cases are all in `UseCaseModule` (Koin resolves
  lazily), so those that need an Android-only repository fail only if resolved.
- `IosKoinGraphTest` resolves an explicit list (accounts, categories, transactions add/find/list,
  budgets, debts, recurring, settings/onboarding, currency, preload). Adding a use case to iOS
  means adding it to the list; the missing repositories are listed in the roadmap.
- Android: `AndroidKoinGraphTest` resolves every store, DAO, repository and use case with the
  app's modules (Robolectric), so the split can't drop a definition.

## Risks / Trade-offs

- **The pin showed the override** → the mapping is reproduced on purpose (D3), proved by the test;
  no data moves.
- **Koin `includes` order changes which override wins** → with qualifiers there's nothing left to
  override for DataStores; `AndroidKoinGraphTest` and `StoreFilesTest` cover the rest.
- **`Dispatchers.Main` on iOS without a run loop in tests** → repositories use `io`; tests run
  with `runBlocking`/`runTest`; the smoke app has a main run loop.
- **Two DataStores on one file on iOS** (e.g. `createNumberFormatRepository()` used beside the
  graph) → the factory is kept for tests only, documented, and not used by `:shared`.
- **Koin on Kotlin/Native** → Koin 4.2.2 supports iOS targets; `koin-core` is already in
  core:domain's commonMain and compiles for iOS.
- **The static framework grows** (Room, DataStore, Koin) → expected; checked by the Xcode build.

## Migration Plan

1. Group 1: `StoreFilesTest` records the mapping (no production change). The proposal is amended
   if the result changes the `settings-storage` spec.
2. Group 2: shared/platform modules for dispatchers, datastore, settings, database; qualifiers per
   D1; `AndroidKoinGraphTest`. Android unchanged.
3. Group 3: `SharedRepositoryModule`; `PreloadDefaultDataUseCase`.
4. Group 4: iOS modules, `SharedApp`, `SmokeData`, `IosKoinGraphTest`.
5. Group 5: the smoke app screen.
6. Docs; final verification with an update test on the phone (settings and data kept).

**Rollback:** revert the commits; no data changes location or format.

## Found while applying

- **The pin showed the override (group 1):** since 1.3.7 every app store and both format stores write
  to `expense_manager_settings`; `expense_manager_app_data_store` isn't written. D3 binds `AppStore`
  to the `SettingsStore` instance on purpose, and all DataStore files live in core:datastore (the
  settings file's delegate moved there from core:settings).
- `currentLocaleNumberFormats()` became `expect`/`actual`, so core:settings needs no platform Koin
  module. The unused iOS `createNumberFormatRepository()` was removed: next to the graph it would
  open the settings file a second time.
- Koin's `ScopeRegistry.rootScopeQualifier` is internal; `AndroidKoinGraphTest` uses the root
  scope's qualifier from the running Koin instance.
- `Context.preferencesDataStore` delegates are process-wide: the first Robolectric test to resolve
  the stores pins them to its own files folder. `:app` unit tests run one class per JVM
  (`forkEvery = 1`).
- `BASE_CATEGORY_LIST`/`BASE_ACCOUNT_LIST` moved unchanged (timestamps included), so D5's note on
  timestamps doesn't apply. `PreloadDefaultDataUseCaseTest` is an androidHostTest with mocks, like the
  other domain tests.
- `stopKoin()` doesn't stop DataStores: restarting the graph in one process failed with "multiple
  DataStores active". The iOS stores run in a `DataStoreScope` that `SharedApp.stop()` cancels and
  awaits; the iOS database closes through Koin's `onClose` (`:shared` can't see Room's base class).
- A static framework doesn't carry linker options: `:shared`'s binaries and the smoke app both link
  `-lsqlite3`.
- 32 use cases don't resolve on iOS yet (date range, theme, locale, country, export and what's built
  on them); `IosKoinGraphTest` prints them and the roadmap lists them.
- Final verification found a lint error outside this change (`NotificationCentreScreen` read
  `DateTimeDisplaySettings.current.value` in composition, from commit 2c998c52); fixed with
  `collectAsState()`.
