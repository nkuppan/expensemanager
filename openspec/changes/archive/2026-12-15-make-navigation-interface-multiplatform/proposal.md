# Proposal: make-navigation-interface-multiplatform

## Why

Phase 3, change 20b (decided 14 Dec: 20 splits into 20a, the date and time text, archived
15 Dec, and 20b, this one). Goal behind it: the add/edit transaction form in shared code (21),
whose ViewModel navigates through `AppComposeNavigator`.

core:navigation is an Android library, so no shared ViewModel can depend on it. Yet everything a
ViewModel uses is plain Kotlin: `AppComposeNavigator` turns calls into `NavigationCommand`s on a
`SharedFlow`, and `ExpenseManagerScreens` are `@Serializable` objects and classes. Only two
things are Android: the handler that applies commands to a `NavController` (one caller,
`MainScreen`), and one `NavOptions` (`popUpTo(0)`) carried by "navigate and clear back stack".

Decided 14 Dec: **share the interface only.** No navigation library upgrade; the iOS host that
applies the commands is decided with the real iOS app.

## What Changes

- **core:navigation becomes Kotlin Multiplatform** (`naveenapps.plugin.kmp.library`, Android +
  iosArm64 + iosSimulatorArm64). `commonMain`, packages unchanged: `ExpenseManagerScreens`,
  `ExpenseManagerArgsNames`, `NavigationCommand`, `Navigator`, `AppComposeNavigator`,
  `ExpenseManagerComposeNavigator`, `NavigationModule`.
- **`NavigationCommand.NavigateToRoute`** carries `clearBackStack: Boolean` instead of
  `NavOptions?`; `navigateAndClearBackStack` sets it; the Android handler turns it into today's
  `navOptions { popUpTo(0) }`.
- **The Android handler** becomes an `androidMain` extension,
  `suspend fun AppComposeNavigator.handleNavigationCommands(navController: NavController)`, with
  its `NavController` helpers unchanged (the in-flight-transition guard, results, reset).
  `MainScreen` gains one import; the call is unchanged.
- **`Navigator.navControllerFlow` is removed:** the handler writes it, nothing reads it.
- **Dependencies:** `androidx.navigation.compose` stays `api` in `androidMain` (features still get
  `NavController` through core:navigation); the unused core:designsystem dependency is dropped.
- **Tests:** `NavigatorCommandsTest` (`commonTest`, JVM and iOS simulator): every
  `AppComposeNavigator` call emits the expected command.

## Impact

- User-visible: **none**. Same commands, same handler, same `NavOptions` on Android.
- Modules: core:navigation (build file, source sets, tests), `:app` (`MainScreen` import),
  CLAUDE.md (navigation section and module list). The 36 feature and app files that use
  `AppComposeNavigator` don't change.
- iOS: the navigator, routes and commands compile for iOS; nothing on iOS consumes the commands
  yet.
- Stored data: untouched.
- Release size: expected within ±50 KB of the 20a bundle (14,651,781 bytes).

## Rollback

Revert this change's commits on `main`. Nothing is stored or migrated, so a release containing it
can be rolled back without data loss.

## Out of scope

The iOS navigation host (with the real iOS app), a navigation library upgrade, moving any screen
or `composable<Route>` destination, the transaction form (21).
