# kmp-build Specification

## Purpose

How a module becomes Kotlin Multiplatform in this project: one convention plugin decides the
targets, SDK levels and test setup, so every shared module builds and tests the same way on
Android and iOS.

## Requirements

### Requirement: One convention plugin for shared modules
A module that applies `naveenapps.plugin.kmp.library` SHALL be a Kotlin Multiplatform library
with an Android target and the iOS targets `iosArm64` and `iosSimulatorArm64`. Its Android
compileSdk and minSdk SHALL come from `AndroidConfigExt.kt`, its Android namespace SHALL be
derived from the module path, and its JVM target SHALL match the Android modules (17). Modules
SHALL NOT set these values themselves.

#### Scenario: Compiling core:foundation for every target
- **WHEN** `./gradlew :core:foundation:assemble :core:foundation:compileKotlinIosArm64 :core:foundation:compileKotlinIosSimulatorArm64` runs on a Mac with Xcode
- **THEN** the Android library and both iOS compilations succeed

#### Scenario: Namespace from the module path
- **WHEN** the plugin is applied to `:core:foundation`
- **THEN** the Android namespace is `com.naveenapps.expensemanager.core.foundation`

### Requirement: Shared code compiles without JVM or Android APIs
Code in a shared module's `commonMain` source set SHALL compile against Kotlin common libraries
only. A `java.*` or `android.*` import in `commonMain` SHALL fail compilation.

#### Scenario: A JVM import slips into common code
- **WHEN** a file in `core/foundation/src/commonMain` imports `java.util.Locale`
- **THEN** `compileKotlinIosArm64` fails with an unresolved reference

### Requirement: Common tests run on Android and on the iOS simulator
Tests in a shared module's `commonTest` SHALL run both as Android host (JVM) tests and on the
iOS simulator. Tests that need JVM-only reference code SHALL live in the Android host test
source set (`androidHostTest`).

#### Scenario: Running core:foundation's tests
- **WHEN** `./gradlew :core:foundation:allTests` runs on a Mac with Xcode
- **THEN** the `commonTest` tests run for the Android host target and for `iosSimulatorArm64`,
  and all pass

### Requirement: Android builds don't need a Mac
Android builds, unit tests and lint SHALL keep working on hosts without Xcode (Linux CI). Apple
targets SHALL be skipped there, not fail the build.

#### Scenario: CI on Linux
- **WHEN** `./gradlew assembleDebug test lintDebug` runs on Linux
- **THEN** it succeeds, and the Apple targets of shared modules are skipped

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

### Requirement: Android resources in multiplatform modules
A multiplatform module with `src/androidMain/res` or `src/androidMain/assets` SHALL get Android
resource processing, and its host tests SHALL include the Android resources, so resource lookups
work in the app and under Robolectric.

#### Scenario: core:data strings and assets after the move
- **WHEN** `./gradlew :core:data:testAndroidHostTest` runs
- **THEN** `DateRangeFilterRepositoryImplTest` and `ThemeRepositoryImplTest` read their strings, and `CountriesJsonTest` reads all 246 countries from `countries.json`
