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

### Requirement: Pickers, attachments and helpers are shared code
The date, time, month and year pickers, the icon and colour pickers, the attachment tiles,
viewer and picker sheet, `IconAndBackgroundView`, `IconOrCustomImage`, `MultiSelectionSheet`,
`AmountSummaryView`, `ObserveAsEvents`, `BackHandler` and `Category.displayName()` SHALL be in
core:designsystem's `commonMain` with the same packages and public API as before, and SHALL
compile and render on Android and iOS. `TransactionItem` and `PieChartView` SHALL stay in
`androidMain` until their own changes.

#### Scenario: iOS builds
- **WHEN** `./gradlew :core:designsystem:compileKotlinIosArm64 :core:designsystem:compileKotlinIosSimulatorArm64` runs
- **THEN** it succeeds

#### Scenario: Android looks the same
- **WHEN** `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true` runs after groups 3–5
- **THEN** every recorded screenshot matches without re-recording

### Requirement: Single-select account and category sheets are shared
`AccountItem`, `AccountSelectionScreen`, `CategoryItem` and `CategorySelectionScreen` SHALL be
stateless components in core:designsystem's `commonMain` (package
`…core.designsystem.selection`) with the parameters and behaviour they had in feature:account and
feature:category; category search SHALL match the name shown, so built-in categories are found
by their translated name.

#### Scenario: Sheets render on the iOS simulator
- **WHEN** `DesignSystemGalleryRenderTest` runs with `./gradlew :core:designsystem:iosSimulatorArm64Test`
- **THEN** the gallery's account and category sheets render, and "Select Account", "Select Category" and a translated built-in category name are found

#### Scenario: Features build with the moved sheets
- **WHEN** `./gradlew assembleDebug lintDebug` runs
- **THEN** it succeeds with the sheets imported from core:designsystem

### Requirement: Shared helpers match the Android ones
The shared start-of-day, current month and year, and colour-string helpers SHALL give the same
results as core:common's helpers they replace, so stored colour strings and picked dates are
unchanged.

#### Scenario: Equivalence on the JVM
- **WHEN** `SharedHelpersEquivalenceTest` runs with `./gradlew :core:designsystem:testAndroidHostTest`
- **THEN** every day of 2024 and 2026 in four time zones and every picker colour give identical results from the old and new helpers

### Requirement: Image picking is optional per platform
Shared components SHALL get image picking through `rememberImagePickerActions()`, which SHALL
return the Android launchers on Android and `null` on iOS; when it is `null`, add-photo and
add-attachment options SHALL be hidden.

#### Scenario: iOS has no photo picker yet
- **WHEN** `PlatformPiecesRenderTest` calls `rememberPlatformImagePicker` on the iOS simulator
- **THEN** it returns `null`, so shared screens hide their photo and add-attachment options

#### Scenario: Android still picks photos
- **WHEN** the phone test adds an attachment to a transaction and a photo to a category
- **THEN** both work as in 1.4.38

### Requirement: Transaction rows are shared
`TransactionItem` SHALL be in core:designsystem's `commonMain`, showing the row's day in the
user's date format through core:settings and resolving stored colours with Android's
`getColorValue` rules (empty or unparseable → black).

#### Scenario: iOS builds
- **WHEN** `./gradlew :core:designsystem:compileKotlinIosArm64 :core:designsystem:compileKotlinIosSimulatorArm64` runs
- **THEN** it succeeds

#### Scenario: Colours resolve as before
- **WHEN** `SharedHelpersEquivalenceTest` compares `parseColorIntOr` with `getColorValue` for empty, null, valid, named and invalid colours
- **THEN** every result is identical
