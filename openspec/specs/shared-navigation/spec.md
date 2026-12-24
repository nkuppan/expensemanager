# shared-navigation Specification

## Purpose

How screens are navigated in shared code: ViewModels call `AppComposeNavigator`, which emits platform-free `NavigationCommand`s for the shared `ExpenseManagerScreens` routes; each platform applies them (Android through its `NavController` handler).

## Requirements

### Requirement: The navigation interface is shared code
`AppComposeNavigator`, `ExpenseManagerComposeNavigator`, `NavigationCommand`,
`ExpenseManagerScreens`, `ExpenseManagerArgsNames` and applying commands to a `NavController`
(`handleNavigationCommands`) SHALL be in core:navigation's `commonMain`, with the same packages and
calls, and SHALL compile for Android and iOS.

#### Scenario: iOS builds
- **WHEN** `./gradlew :core:navigation:compileKotlinIosArm64 :core:navigation:compileKotlinIosSimulatorArm64` runs
- **THEN** it succeeds

#### Scenario: Calls emit the same commands everywhere
- **WHEN** `NavigatorCommandsTest` runs with `./gradlew :core:navigation:allTests`
- **THEN** each navigator call emits its command on the JVM and the iOS simulator, and resetting to an empty list emits nothing

### Requirement: Navigation behaves as before on Android
The Android handler SHALL apply every command as before: navigate, navigate and clear the back
stack (`popUpTo(0)`), back, results, reset, and ignore a command that arrives while a transition
is in progress.

#### Scenario: Phone test
- **WHEN** the phone test goes back by arrow and gesture, double-taps back, and finishes onboarding (clearing the back stack to Home, or resetting it to add transaction over Home)
- **THEN** every screen change is as in 1.4.38 and nothing crashes

### Requirement: The app shell is shared code
The `NavHost`, the routes whose screens are shared, Home's bottom bar and tab switching, and the
screen-view analytics listener SHALL be in the `:appshell` module's `commonMain` and SHALL compile
for Android and iOS. Routes and Home tabs whose screens are platform code SHALL be supplied by the
platform, and every route SHALL be registered exactly once.

#### Scenario: iOS builds
- **WHEN** `./gradlew :appshell:compileKotlinIosSimulatorArm64 :shared:linkDebugFrameworkIosSimulatorArm64` runs
- **THEN** it succeeds

#### Scenario: Every route is registered on Android
- **WHEN** the route registration test runs on the Android host
- **THEN** all 32 `ExpenseManagerScreens` routes resolve to a destination and none is registered twice
