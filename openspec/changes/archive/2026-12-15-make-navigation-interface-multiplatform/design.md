# Design: make-navigation-interface-multiplatform

## Context

core:navigation (5 files, 380 lines) is an Android library. `Navigator` has `navigationCommands`
(a `MutableSharedFlow<NavigationCommand>`) and `navControllerFlow` (a
`MutableStateFlow<NavController?>` set by the handler, read by nobody: no use outside the module).
`AppComposeNavigator` adds the abstract calls and `handleNavigationCommands(navController)`, whose
`NavController` extensions apply each command (ignoring one that arrives mid-transition, results
through `SavedStateHandle`, reset). Callers today: `navigateAndClearBackStack` and
`resetBackStackTo` from onboarding only; the result commands and `popUpTo` have no callers (kept,
API unchanged). `ExpenseManagerComposeNavigator` implements the calls; only
`navigateAndClearBackStack` builds `NavOptions` (`popUpTo(0)`). `ExpenseManagerScreens` imports
only `kotlinx.serialization.Serializable`. `handleNavigationCommands` has one caller,
`app/…/MainScreen.kt`. The module has no tests and its core:designsystem dependency is unused.

## Decisions

### D1. Share the interface, keep the handler on Android (decided 14 Dec)
Everything but the handler goes to `commonMain` unchanged in package and API.
- *JetBrains navigation-compose in `commonMain`*: lost (14 Dec); lifts Android from navigation
  2.9.7 to 2.10.0 for no Android benefit, and the iOS host isn't designed yet.

### D2. `clearBackStack` instead of `NavOptions`
`NavigateToRoute(route: Any, clearBackStack: Boolean = false)`; the handler calls
`navigate(route, if (clearBackStack) navOptions { popUpTo(0) } else null)`, exactly today's call.
- *An `expect class` for options*: lost; one flag is all the app uses.
- *Keep `NavOptions` in an `androidMain` subclass*: lost; ViewModels would build commands that
  shared code can't see.

### D3. The handler becomes an `androidMain` extension
`suspend fun AppComposeNavigator.handleNavigationCommands(navController: NavController)` in
`androidMain/…/NavControllerCommands.kt`, with the private `NavController` helpers moved as they
are. Kotlin calls an extension like a member, so `MainScreen`'s call doesn't change; it adds the
import.
- *`expect fun` on the class*: lost; the parameter type (`NavController`) is Android-only.

### D4. `navControllerFlow` goes
Written by the handler, read nowhere (checked over every module). Keeping it would need a
platform type in shared code.
- *Keep it typed `Any?`*: lost; dead state with a weaker type.

### D5. Build
`naveenapps.plugin.kmp.library` + `kotlin("plugin.serialization")` (as core:data and
core:datastore). `commonMain`: kotlinx-serialization-json, coroutines, Koin core. `androidMain`:
`api(libs.androidx.navigation.compose)`. No Compose plugin: the module has no composables. The
unused core:designsystem dependency is dropped.
- Risk: a feature relied on core:navigation for Compose or design-system classes → the Android
  build of every feature in the verify tasks; fix by adding the dependency to that feature, not
  back to core:navigation.

## Risks

- Koin can't resolve `AppComposeNavigator` → `NavigationModule` keeps its `single`;
  `AndroidKoinGraphTest` resolves every ViewModel.
- A command is applied differently → handler code moved, not rewritten; `NavigatorCommandsTest`
  pins what every call emits (the result calls included); the phone test covers back, the
  double-tap guard, and onboarding's clear and reset.

## Migration and rollback

No stored data. Rollback = revert the commits; a release containing this change can be rolled
back freely.

## Found while applying

- **Group 1:** 2.1 (the handler as an `androidMain` extension and `MainScreen`'s import) was done
  with group 1, since the app doesn't compile without it. The handler's `onSubscription` /
  `onCompletion` only fed `navControllerFlow`; without it the handler is a plain `collect`, which
  applies commands the same way. `src/main/AndroidManifest.xml` (empty) is no longer read by the
  multiplatform plugin; it can be deleted with `git rm` (Claude's shell can't delete files).
- **Final verification (15 Dec):** full Android build, tests, lint and spotless green;
  `bundleRelease` 14,653,727 bytes (1,946 above 20a's 14,651,781); iOS `allTests` for
  core:navigation, core:designsystem and :shared plus the framework link green; phone test passed.
  Archived by hand (the OpenSpec CLI isn't reachable from Claude's shell).

