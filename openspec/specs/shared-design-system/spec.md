# shared-design-system Specification

## Purpose

Where the design system's code lives and what keeps it platform-neutral: the theme, tokens, `Em*` components and galleries are Compose Multiplatform code in core:designsystem `commonMain`, rendering on Android and iOS; Android-only APIs sit behind `expect`/`actual` or stay in `androidMain`; and the Play app keeps the stable Material 3 whatever the Compose Multiplatform library asks for.

## Requirements

### Requirement: Theme and components are shared code
The theme (`ExpenseManagerTheme`, `ExpenseManagerPreviewTheme`, `EmTheme` and its tokens) and the
`Em*` components and galleries SHALL be in core:designsystem's `commonMain`, with the same
packages and public API as before, and SHALL compile and render on Android and iOS.

#### Scenario: iOS builds
- **WHEN** `./gradlew :core:designsystem:compileKotlinIosArm64 :core:designsystem:compileKotlinIosSimulatorArm64` runs
- **THEN** it succeeds

#### Scenario: Galleries render on the iOS simulator
- **WHEN** `DesignSystemGalleryRenderTest` runs with `./gradlew :core:designsystem:iosSimulatorArm64Test`
- **THEN** `TokenGallery` and `ComponentGallery` render in light and dark themes and the expected texts and test tags are found

#### Scenario: Android looks the same
- **WHEN** `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true` runs
- **THEN** every recorded screenshot matches without re-recording

#### Scenario: Features don't change
- **WHEN** `./gradlew assembleDebug lintDebug` runs with no feature or `:app` source edited
- **THEN** it succeeds

### Requirement: Android keeps the stable Material 3
Every Android classpath SHALL resolve `androidx.compose.material3:material3` to the catalog's
`material3` version (1.4.0), whatever version the Compose Multiplatform material3 library asks
for.

#### Scenario: Release classpath
- **WHEN** `./gradlew :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency androidx.compose.material3:material3` runs
- **THEN** the selected version is 1.4.0

### Requirement: Android-only code stays at the edges
Shared design-system code SHALL reach Android-only APIs only through `expect`/`actual`
declarations; the Android system-bar colouring SHALL behave as before and the iOS `actual` SHALL
do nothing.

#### Scenario: No Android imports in shared code
- **WHEN** `./gradlew :core:designsystem:compileKotlinIosSimulatorArm64` compiles `commonMain`
- **THEN** it succeeds (an `android.*` or `androidx.core`/`androidx.appcompat` import would fail it)

#### Scenario: System bars on the phone
- **WHEN** the phone test opens the app in light and in dark mode
- **THEN** the status and navigation bar colours and icon contrast are as in 1.4.36
