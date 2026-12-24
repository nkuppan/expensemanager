# Proposal: make-dashboard-multiplatform

## Why
Home is the first screen of the app; its logic and cards should be shared so the iOS app gets the same Home.

## What changes
- KMP module: view models, state/actions, Koin module, Home's budget, category, upcoming and share cards, the customise screen and the notification centre are `commonMain`.
- Android-only: `DashboardScreen`, `HomeReminderBanner` (notification permission) and `SetupChecklistSection` (widget pinning) stay in `androidMain`.
- Seams: `HomeText.kt` (`formatMonthYear`, `formatShortMonth`, `formatPercent`) expect/actual; `ReminderScheduler.checkAndRestartReminder()` replaces the view models' use of core:notification's `NotificationScheduler`.
- What's new moves to Compose resources (`Res.array.whats_new_*`); `checkReleaseNotes` and CLAUDE.md read the new paths.
- `RecurringFrequency.label` moves to feature:transaction `commonMain`.
- No change to behaviour on Android.
