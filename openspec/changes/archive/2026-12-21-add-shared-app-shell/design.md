# Design: add-shared-app-shell

## Context

`app/…/ui/` holds the shell: `MainScreen` (theme, `rememberNavController`, screen-view listener,
`handleNavigationCommands`, quick-add / shared-receipt / auto-backup navigation, 94 lines),
`HomeScreen.kt` (`HomePageNavHostContainer`, `expenseManagerNavigation()` with 32 `composable<…>`
entries, and `HomeScreen` with the bottom bar and `when` over the four tabs; Android permission
code for the reminder primer, 327 lines), `HomeViewModel` (uses core:notification's
`NotificationScheduler`), `HomeScreenBottomBarItems` (`@DrawableRes`/`@StringRes` from `:app`'s
`R`), `ReminderPrimerSheet`, `AppLockScreen`. `ActivityComponentProvider` is already in
core:repository `commonMain`. Screens still `androidMain`: `DashboardScreen`, `AnalysisScreen`,
`TransactionListScreen`, `CategoryTransactionTabScreen`, `BudgetDetailScreen`,
`RecurringTransactionsScreen`/`RecurringTransactionEditScreen`, `AutoBackupScreen`,
`RestoreScreen`, `OnboardingFlowScreen` (entry), `TransactionCreateScreen(shareRepository)`
(Android wrapper; the form itself is shared).

## Decisions

### D1. JetBrains Navigation 2, not Navigation 3 (decided 21 Dec)
`org.jetbrains.androidx.navigation:navigation-compose:2.10.0-rc01` in `commonMain` (the version
paired with CMP 1.12.2). The 32 entries keep their `composable<Route>` form and the navigator's
commands keep their meaning.
- *Navigation 3 (1.2.0-rc01)*: lost (21 Dec): rewrites the host, the command handler and every
  entry for no user benefit now.
- Risk: an rc library and a minor Android bump (2.9.7 → 2.10.0). Mitigation: phone test of every
  navigation path from the navigation-interface change, plus deep entries (quick add, shared
  receipt, auto-backup notification).

### D2. New module `:appshell` (KMP + Compose)
Depends on every feature module, core:navigation, core:designsystem; `:app` and `:shared` depend
on it. Not core:* (core modules don't depend on features); not `:shared` (Android must not
depend on the iOS umbrella).

### D3. `App()` with platform destinations and Home tab slots
```kotlin
@Composable
fun App(
    navigator: AppComposeNavigator,
    componentProvider: ActivityComponentProvider,
    isDarkTheme: Boolean,
    landing: ExpenseManagerScreens,
    platform: PlatformShell,                       // Android: real screens; iOS: placeholders
    onNavController: (NavHostController) -> Unit = {}, // Android's intent-driven navigation
)
```
`PlatformShell` holds `destinations: NavGraphBuilder.(ActivityComponentProvider) -> Unit` and
`homeTab: @Composable (HomeTab) -> Unit` and `homeOverlay: @Composable () -> Unit` (Android: the
reminder primer and its permission). Shared routes are registered by `App()`; a route is
registered exactly once (a test checks no duplicates and that all 32 routes are present on
Android).
- *An `expect fun` per screen*: lost; 10+ seams that disappear as screens move.

### D4. Command handler to `commonMain`
`handleNavigationCommands(navController)` and its helpers move to core:navigation `commonMain`
unchanged (`popUpTo(0)` for `clearBackStack`, the in-transition guard, results through
`SavedStateHandle`). `androidx.navigation.compose` leaves core:navigation's `androidMain`; the
JetBrains artifact goes in `commonMain` as `api`. `NavigatorCommandsTest` keeps pinning emissions.

### D5. Home moves, permissions stay
`HomeScreen`, `HomeViewModel` (`NotificationScheduler` → `ReminderScheduler`, which already has
`checkAndRestartReminder()`), and the bottom bar move to `:appshell`; the four bar icons and labels
become Compose resources (strings copied with all 16 languages; icons as vector XML with literal
colours). The permission launcher and `ReminderPrimerSheet` stay in `:app` (via `homeOverlay`).

### D6. Analytics listener shared
`addOnDestinationChangedListener` exists on the multiplatform `NavController`; the class-name
screen naming moves unchanged.

### D7. iOS
`SharedScreens.app(): UIViewController` = `ComposeUIViewController { App(…, platform = IosShell) }`
with `IosShell` registering a shared `NotAvailableYetScreen` for the Android-only routes and tabs,
and a no-op `ActivityComponentProvider` (share/review do nothing yet). The smoke app adds an "App"
tab. `IosKoinGraphTest` gains the shell's view models.

## Risks
- Koin: `HomeViewModel` moves module → `AndroidKoinGraphTest` resolves it.
- Resources: bottom-bar strings and icons duplicated from `:app` → a parity test like
  `CategoryNamesParityTest` until `:app`'s copies are deleted in this change (they are only used
  by the bar).
- Release size: the JetBrains navigation artifact maps to androidx on Android; check `bundleRelease`
  size against the previous build (±100 KB).
- iOS memory/startup of a 30-route graph: measured on the simulator in the smoke app.

## Migration and rollback
No stored data changes. Rollback = revert the change; navigation 2.9.7 and the `:app` shell come
back as they were.
