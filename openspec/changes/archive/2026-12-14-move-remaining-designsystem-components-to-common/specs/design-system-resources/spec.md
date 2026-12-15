## MODIFIED Requirements

### Requirement: Design-system resources are shared
The design system's strings (every language), icons, illustrations and font SHALL live in
core:designsystem's `commonMain/composeResources` and be read through its generated `Res` class,
on Android and iOS; no module SHALL read them through Android `R`. The built-in category names
SHALL also stay in core:common for non-Compose code, and both copies SHALL be identical in every
language.

#### Scenario: Every language has every string
- **WHEN** `StringResourcesTest` compares each language's `composeResources` strings file with English, and reads strings with an apostrophe and a `%1$s` argument through `Res`
- **THEN** every language has the same 61 strings, the two view-model error texts are in core:common in every language, and the texts read as Android showed them

#### Scenario: Category names match core:common
- **WHEN** `CategoryNamesParityTest` compares each language's 11 `category_*` strings in core:designsystem's `composeResources` with core:common's `res`
- **THEN** they are identical

#### Scenario: Screens look the same
- **WHEN** `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true` runs
- **THEN** every recorded screenshot matches without re-recording

#### Scenario: The shared module builds for iOS
- **WHEN** `./gradlew :core:designsystem:compileKotlinIosSimulatorArm64` runs
- **THEN** it succeeds and generates `Res` with the strings, drawables and font
