# dependency-injection Specification

## Purpose

How the Koin graph is assembled: each data layer defines its Koin module once in shared code and takes only platform objects from a small platform module, so Android and iOS start the same definitions. DataStore files are always resolved by name, and each store keeps the file it used before. iOS starts the shared graph with SharedApp and seeds the default data once.

## Requirements

### Requirement: Shared Koin definitions per layer
Each data layer (core:datastore, core:settings, core:database, core:data) SHALL define its shared
Koin definitions once in commonMain and take only platform-specific objects (files, the database
instance, Android services) from a platform module. Android SHALL keep its module names and module
list.

#### Scenario: Android resolves everything it did before
- **WHEN** `AndroidKoinGraphTest` starts Koin with the app's module list under Robolectric
- **THEN** every store, DAO, repository and use case resolves

#### Scenario: Dispatchers are shared
- **WHEN** the Android or the iOS graph resolves `AppCoroutineDispatchers`
- **THEN** it gets `Dispatchers.Main`, `Dispatchers.IO` and `Dispatchers.Default`

### Requirement: Every store has a named file
Stores SHALL get their DataStore through a named qualifier, never by type alone. On Android each
store SHALL keep writing to the file it wrote to before this change.

#### Scenario: Store files are pinned
- **WHEN** `StoreFilesTest` writes a marker key through every store with the app's modules
- **THEN** each marker lands in the file recorded for that store before the module split

### Requirement: The iOS graph runs the shared data layer
On iOS, `SharedApp.start()` SHALL start Koin with the shared definitions and iOS files under
Application Support, and seed the default categories and accounts once. The use cases listed in
`IosKoinGraphTest` SHALL resolve and work against a real database and real stores.

#### Scenario: Listed use cases resolve on iOS
- **WHEN** `IosKoinGraphTest` starts the graph in a temporary directory on the iOS simulator
- **THEN** every use case in its list resolves

#### Scenario: Default data is seeded once
- **WHEN** the graph is started twice in the same directory
- **THEN** there are 11 categories and 3 accounts, not twice as many

#### Scenario: Data survives a restart
- **WHEN** an account and an expense are added, Koin is stopped and started again in the same directory
- **THEN** the summary shows the account with its balance reduced by the expense and one transaction

### Requirement: Default data is shared code
The default categories and accounts and the "only once" rule SHALL live in core:domain
(`PreloadDefaultDataUseCase`), used by Android and iOS.

#### Scenario: Android seeds the same data
- **WHEN** a fresh Android install starts
- **THEN** it has the same 11 categories and 3 accounts, with the same ids, names, icons and default keys as before
