## MODIFIED Requirements

### Requirement: CI tests shared code on the JVM and on iOS
CI SHALL run `allTests` for every shared module (core:foundation, core:model, core:repository,
core:domain, core:datastore, core:database, core:settings, core:data, :shared) on a macOS runner
for every pull request and push to `main`, so their `commonTest` and `androidHostTest` tests run on
the JVM and their `commonTest` and `iosTest` tests run on the iOS simulator. It SHALL also link the
simulator framework.

#### Scenario: A shared test breaks on iOS only
- **WHEN** a pull request makes a `commonTest` test fail on `iosSimulatorArm64` but not on the JVM
- **THEN** the `shared-ios` job fails

#### Scenario: Domain JVM tests run on CI again
- **WHEN** the `shared-ios` job runs
- **THEN** core:domain's `androidHostTest` tests (Mockito-based) run and must pass, although the
  Linux `unit-test` job's `debugCoverage` doesn't include KMP modules

#### Scenario: Database tests run on CI
- **WHEN** the `shared-ios` job runs
- **THEN** `:core:database:allTests` runs `MigrationSqlTest` on the JVM and the simulator, and `DatabaseRoundTripTest` on the simulator

#### Scenario: Number formatting is checked on both platforms
- **WHEN** the `shared-ios` job runs
- **THEN** `:core:settings:allTests` runs `NumberFormatContractTest` on the JVM and the simulator

#### Scenario: Repository tests run on CI
- **WHEN** the `shared-ios` job runs
- **THEN** `:core:data:allTests` runs core:data's Robolectric tests on the JVM and `RepositoryRoundTripTest` on the simulator

## ADDED Requirements

### Requirement: Android resources in multiplatform modules
A multiplatform module with `src/androidMain/res` or `src/androidMain/assets` SHALL get Android
resource processing, and its host tests SHALL include the Android resources, so resource lookups
work in the app and under Robolectric.

#### Scenario: core:data strings and assets after the move
- **WHEN** `./gradlew :core:data:testAndroidHostTest` runs
- **THEN** `DateRangeFilterRepositoryImplTest` and `ThemeRepositoryImplTest` read their strings, and `CountriesJsonTest` reads all 246 countries from `countries.json`
