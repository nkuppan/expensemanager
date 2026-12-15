## ADDED Requirements

### Requirement: core:data's repositories are shared code
core:data SHALL be a Kotlin Multiplatform module. The repositories that work only on the
database, the settings stores and other shared modules, and the mappers and DTOs, SHALL be in
`commonMain`. Code that needs Android APIs (Firebase, `Context`, resources, assets, files, share,
images, locale and theme), the Koin modules, backup and export SHALL be in `androidMain`.

#### Scenario: Compiling core:data for iOS
- **WHEN** `./gradlew :core:data:compileKotlinIosArm64 :core:data:compileKotlinIosSimulatorArm64` runs on a Mac with Xcode
- **THEN** both compilations succeed

#### Scenario: Repositories round-trip on iOS
- **WHEN** `RepositoryRoundTripTest` saves accounts, categories, a transaction, a budget and a debt entry through the repositories on an iOS database and reads them back
- **THEN** every domain model reads back equal, and a filtered transaction query returns the saved transaction with its account and category

#### Scenario: No JVM-only exceptions in shared code
- **WHEN** core:data's `commonMain` is searched for `java.` and `KotlinNullPointerException`
- **THEN** there are no matches
