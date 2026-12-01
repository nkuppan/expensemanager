## ADDED Requirements

### Requirement: One object graph on iOS
The iOS app SHALL build its repositories and use cases through Koin, started once by `initKoin()`
from `:shared` with the public module list `iosModules`. Bindings whose implementation is shared
SHALL be declared once in `commonMain` and used by both Android and iOS; iOS SHALL add only its
platform modules (files, database, dispatchers, and platform repositories).

#### Scenario: Everything iOS should have resolves
- **WHEN** `IosKoinGraphTest` starts Koin with `iosModules` in a temporary folder on the iOS simulator
- **THEN** every class in its `availableOnIos` list resolves, including all ten shared repositories, `CalendarWeeksRepository`, `DevicePropertyRepository`, `CountryRepository`, `AddAccountUseCase` and `GetAllAccountsUseCase`

#### Scenario: What isn't on iOS yet is listed, not hidden
- **WHEN** the same test resolves each class in its `notYetOnIos` list (period filter → change 15; theme and language → Phase 3; export → Phase 4)
- **THEN** each one fails to resolve, and the test names the class if it unexpectedly resolves

#### Scenario: Starting twice
- **WHEN** `initKoin()` is called a second time in the same process
- **THEN** it returns without starting another Koin instance

### Requirement: One file, one store
On iOS each settings file SHALL have exactly one `DataStore` instance, with the same file names as
Android (`expense_manager_app_data_store`, `expense_manager_device_local`,
`expense_manager_settings`) under Application Support. The device-local file SHALL only be used by
the stores that are device-local on Android.

#### Scenario: Every store writes and reads back through Koin
- **WHEN** `IosKoinGraphTest` writes one value through each store resolved from Koin and reads it back
- **THEN** every value reads back and no store reports a second DataStore for the same file

### Requirement: Real data from Swift
Swift SHALL be able to read and write the database through shared use cases with plain values:
`Accounts.list()` returns the saved accounts (id, name, type name, balance) and
`Accounts.add(name)` saves a regular account with that name.

#### Scenario: Data survives a restart
- **WHEN** `IosKoinGraphTest` adds an account through `Accounts.add`, stops Koin, starts it again on the same folder and calls `Accounts.list()`
- **THEN** the list contains that account

#### Scenario: The smoke app shows saved accounts
- **WHEN** an account is added in the smoke app's Accounts section on the simulator and the app is relaunched
- **THEN** the account is listed again

### Requirement: Platform repositories on iOS
iOS SHALL provide `CalendarWeeksRepository` from `NSCalendar`, `DevicePropertyRepository` from
`UIDevice`, `NSBundle` and the current locale's region, and `CountryRepository` from the same
countries data Android ships.

#### Scenario: Calendar weeks match Android
- **WHEN** `CalendarWeeksContractTest` computes weeks in month and in year for fixed instants with the regions `en_US`, `de_DE` and `ar_SA` on the Android host (`java.util.Calendar`) and the iOS simulator (`NSCalendar`)
- **THEN** both give the same, recorded values

#### Scenario: Same countries on both platforms
- **WHEN** `CountriesJsonTest` decodes the generated constant and the Android asset
- **THEN** the text is identical and both decode to the same 246 countries

#### Scenario: Region guess on iOS
- **WHEN** `getRegionCountryCodes()` runs on the simulator with region India
- **THEN** it returns `[RegionGuess("IN", "locale")]`
