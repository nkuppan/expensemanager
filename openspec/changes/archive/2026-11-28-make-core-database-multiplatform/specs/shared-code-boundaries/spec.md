## ADDED Requirements

### Requirement: core:database is shared code
core:database SHALL be a Kotlin Multiplatform module built with `naveenapps.plugin.kmp.library`
and `naveenapps.plugin.room`. Its entities, DAOs, converters, migrations and database class SHALL
be in `commonMain`, which SHALL depend only on core:model, core:foundation, Room 3, `androidx.sqlite`
and kotlinx-coroutines-core. Android-only code (the Koin module and `PendingDatabaseRestore`) SHALL
be in `androidMain`.

#### Scenario: Compiling core:database for iOS
- **WHEN** `./gradlew :core:database:compileKotlinIosArm64 :core:database:compileKotlinIosSimulatorArm64` runs on a Mac with Xcode
- **THEN** both compilations succeed, with Room's generated code for each target

#### Scenario: No JVM UUIDs in shared code
- **WHEN** core:database's `commonMain` is searched for `java.util`
- **THEN** there are no matches
