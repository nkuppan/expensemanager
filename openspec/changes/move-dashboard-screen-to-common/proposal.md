# Proposal: move-dashboard-screen-to-common

## Why
Parity plan step 1 (roadmap, 21 Dec): iOS Home is empty because `DashboardScreen` is Android code.

## What changes
- `DashboardScreen` moves to feature:dashboard `commonMain`, unchanged in look and behaviour on Android.
- Platform seams (`DashboardPlatform.kt`, expect/actual): `ReminderBannerItem`, `SetupChecklistSection`,
  `SetupChecklistPhoneState` (Android: the existing permission and widget code; iOS: no banner,
  only the legacy getting-started card), `rememberShareApp()` (Android: tagged Play link; iOS: share
  sheet with the web link).
- The period label uses feature:filter's new public `dateRangeNameWithDates` (same strings as
  core:common's `DateRangeText.nameWithDates` in all 16 languages, checked).
- iOS: `IosShell` shows `DashboardScreen` in Home's first tab; `IosAutoBackupRepository`
  placeholder (automatic backup off) so `DashboardViewModel` and `SetupChecklistViewModel` resolve.
