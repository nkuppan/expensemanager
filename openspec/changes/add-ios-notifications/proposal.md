# Proposal: add-ios-notifications

## Why
Parity plan step 3 (roadmap, 21 Dec): iOS has no reminders or alerts. `IosReminderScheduler` and
`IosBudgetAlertTrigger` are placeholders; nothing runs in the background (no WorkManager).

## What changes (decided 24 Dec: pre-scheduled; permission asked as on Android)
- **Pre-scheduled local notifications** (`UNUserNotificationCenter`): every app open, save and
  setting change re-plans what is due, so nothing needs to run in the background.
  - Daily reminder: the next 7 days as one-off notifications at the saved time; today's is removed
    once something is logged today (Android skips a day that is already logged).
  - Upcoming bills and debt due: one notification per due date in the next 30 days, at the
    reminder time the evening before (as Android's heads-up).
  - Weekly summary: Sunday 19:00 with the figures known at the last open ("this week so far").
  - Budget alerts: posted right after a save that crosses 80 % / 100 % (same rule and
    "sent once" keys as Android's `BudgetAlertWorker`, moved to shared code).
- **Recurring transactions** come due when the app opens (the use case already runs on start on
  Android too); iOS doesn't post them in the background.
- **Shared rules:** the text and the "what is due" decisions move from core:notification's workers
  to core:domain / core:data `commonMain` (one planner, `NotificationPlanner`), so both platforms
  say the same thing; Android keeps WorkManager and its exact timing.
- **Permission:** asked as on Android (onboarding's notifications page, the reminder primer after
  the first expense); once denied, Settings → Reminders opens iOS Settings.
- **iOS-only screens:** the reminder banner, setup checklist reminder step and Reminder screen
  get their iOS actuals.
- Strings: core:notification's 35 strings become Compose resources used by both platforms.

## Not in this change
Background refresh (`BGAppRefreshTask`), notification actions (Android's quick-log buttons),
automatic backup (step 4).
