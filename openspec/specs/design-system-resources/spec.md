# design-system-resources Specification

## Purpose

Where the design system's strings, icons, illustrations and font live and how code reads them: Compose Multiplatform resources in core:designsystem, read through the generated `Res` on Android and iOS, icons resolved by name in shared code, and the home-screen widget's Android copy of the icons generated from the same files.

## Requirements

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

### Requirement: Stored icon names resolve everywhere
A category's or account's stored icon name SHALL resolve to its drawable in shared code, whether it
is a plain name or a qualified Android resource name; an unknown name SHALL resolve to
`account_balance`. Newly picked icons SHALL be stored as plain names.

#### Scenario: Default data and picked icons
- **WHEN** `EmIconNamesTest` resolves every icon of the default data and every picker icon, as `name` and as `com.naveenapps.expensemanager:drawable/name`
- **THEN** each resolves to the drawable with that name

#### Scenario: Unknown name
- **WHEN** `EmIconNamesTest` resolves `"no_such_icon"`
- **THEN** it gets `account_balance`

#### Scenario: Picking an icon
- **WHEN** the phone test picks an icon for a new category and reopens it after restarting the app
- **THEN** the same icon shows, and the stored name is plain

### Requirement: The widget shows the same icons
The home-screen widget SHALL draw category icons from Android drawables generated at build time
from the design system's `composeResources`, resolving names by the same rule.

#### Scenario: Every icon has a widget drawable
- **WHEN** `WidgetIconsTest` maps every picker and default-data icon name, in both forms
- **THEN** each maps to its own drawable, not the wallet fallback

#### Scenario: A picked icon on the widget
- **WHEN** the phone test adds the widget after an expense in a category with a picked icon
- **THEN** the widget shows that icon
