# Proposal: add-shared-app-shell

## Why
Every feature module is now Kotlin Multiplatform, but the app shell (the one `NavHost`, its 32
routes, Home's bottom bar and tabs, screen analytics) lives in `:app` on androidx Navigation
2.9.7 with Android `R` resources. iOS can't show more than the transaction form. The 16 Dec
decision is that Compose draws navigation on iOS too; this change makes that shell shared code.

## What changes
- **JetBrains multiplatform Navigation 2** (`org.jetbrains.androidx.navigation:navigation-compose`
  2.10.0-rc01, paired with Compose Multiplatform 1.12.2; on Android it resolves to androidx
  Navigation 2.10.0, up from 2.9.7). Same `NavHost` / `composable<Route>` / type-safe route API.
- **New KMP module `:appshell`** with a shared `App()` composable: the theme, the `NavHost`, every
  route whose screen is shared, Home's bottom bar and tab switching (`HomeScreen`,
  `HomeViewModel`, `HomeScreenBottomBarItems` with Compose resources), and the screen-view
  analytics listener.
- **Platform destinations and slots:** routes and Home tabs whose screens are still Android-only
  (Dashboard, Analysis, transaction list, category transactions, budget details, recurring,
  backup & restore, the onboarding flow entry) are supplied by the platform: Android passes its
  screens; iOS passes a shared "not available yet" placeholder.
- **core:navigation:** `handleNavigationCommands(NavController)` moves from `androidMain` to
  `commonMain` (the `NavController` is multiplatform now).
- **`:app`** keeps `MainActivity`, app lock, the reminder primer (notification permission) and the
  quick-add / shared-receipt / auto-backup intents, and hosts `App()`.
- **iOS smoke app:** a new "App" tab opens `SharedScreens.app()` (`ComposeUIViewController { App(…) }`).
- No user-visible change on Android.

## Not in this change
- The real iOS app (replaces the smoke app later), iOS platform services (Phase 4), moving the
  remaining Android-only screens (Vico charts, backup flows, permissions) to shared code, and
  Navigation 3.
