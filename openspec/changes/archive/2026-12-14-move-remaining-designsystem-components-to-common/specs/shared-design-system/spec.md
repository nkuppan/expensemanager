## ADDED Requirements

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
