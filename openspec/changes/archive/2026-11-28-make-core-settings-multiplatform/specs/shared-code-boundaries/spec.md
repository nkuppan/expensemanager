## ADDED Requirements

### Requirement: core:settings is shared code
core:settings SHALL be a Kotlin Multiplatform module built with `naveenapps.plugin.kmp.library`.
Its model, interfaces, settings store and formatting rules SHALL be in `commonMain`. Only the
locale number symbols (`LocaleNumberFormats`), the Koin module and the iOS factory SHALL be
platform code.

#### Scenario: Compiling core:settings for iOS
- **WHEN** `./gradlew :core:settings:compileKotlinIosArm64 :core:settings:compileKotlinIosSimulatorArm64` runs on a Mac with Xcode
- **THEN** both compilations succeed

#### Scenario: No java.text in shared code
- **WHEN** core:settings' `commonMain` is searched for `java.`
- **THEN** there are no matches
