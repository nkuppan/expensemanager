# Design: add-ios-notifications

## Context
Android: `NotificationScheduler` (645 lines) schedules WorkManager jobs and an exact alarm; workers
decide content at run time (`NotificationWorker` skips a day already logged, `WeeklySummaryWorker`,
`UpcomingRecurringWorker`, `DebtDueWorker`, `BudgetAlertWorker`, `RecurringTransactionWorker`).
Shared interfaces: `ReminderScheduler`, `BudgetAlertTrigger` (core:repository). iOS cannot run code
at a chosen time without the app; it can deliver notifications scheduled earlier (limit 64 pending).

## Decisions
### D1. One shared planner, two deliverers
`NotificationPlanner` (commonMain) turns the app's data and settings into `PlannedNotification`s
(id, time, kind, title, body, deep-link route). Android's workers call it for "now" (unchanged
timing); iOS's `IosNotificationScheduler` asks it for the next N and replaces its pending ones.
- *Port each worker separately for iOS*: lost; two copies of every rule.

### D2. Re-plan triggers on iOS
App start, return to foreground, after a save/delete (transactions, recurring, debts, budgets),
after reminder/upcoming settings change. Ids are stable per kind and date, so re-planning replaces.
Budget: max 64 pending; plan 7 reminders + up to 40 upcoming/debt + 1 weekly.
- *As built*: instead of a call after every save, `IosNotificationScheduler` watches what the plan
  reads (reminder settings, last active day, transactions, recurring, debts, currency) and re-plans
  500 ms after it changes; plus app start and `UIApplicationWillEnterForeground`. No Background App
  Refresh (decided 24 Dec). Budget alerts show while the app is open too (delegate `willPresent`:
  banner, list, sound; decided 24 Dec). Tapping a notification opens the app (no deep link yet).

### D3. Daily reminder skip
Android skips at fire time; iOS removes today's pending reminder when `lastActiveDay` becomes today.

### D4. Weekly summary content
Computed at plan time (iOS) vs fire time (Android). Decided: same text. iOS only adds expenses while
the app runs and re-plans after every save, so the planned totals are the fire-time totals.

### D5. Text in Compose resources
core:notification strings move to a shared module's `composeResources` (core:designsystem or a
new `core:notification-text`); Android's workers read them with `getString` (suspend) —
pinned by a parity test against the current Android output in all 16 languages.
- *As built (task 1.1–1.3)*: the strings are copied into core:notification's own composeResources
  and Android keeps reading its resources through `AndroidNotificationText`; the shared rules take a
  `NotificationText`, so Android's output is unchanged by construction. `NotificationStringsParityTest`
  keeps both copies identical; the Android copies go once nothing reads them.

### D6. Permission
`NotificationPermission` expect/actual (status, request, open settings) used by onboarding, the
reminder primer, the reminder banner, the checklist and the Reminder screen, replacing their
Android-only code paths where shared.
- *As built*: `rememberNotificationPermission()` in core:designsystem (`isGranted`, `isReady`,
  `shouldShowRationale`, `canShowSystemDialog(asksSoFar)`, `request`, `openSettings`; Android on
  accompanist, iOS on `UNUserNotificationCenter`). The Reminder screen, the onboarding flow, the
  primer sheet (now appshell's `ReminderPrimerOverlay`), the reminder banner and the setup checklist
  are commonMain; `ReminderScreen` and `Onboarding` are shared routes. The widget stays Android
  (`rememberHomeWidget` / `rememberCanAddWidget` are null / false on iOS).

## Risks
- Android behaviour changes while moving rules: the planner is pinned by tests against the
  current workers' outputs (same inputs → same text and decision).
- iOS 64-notification cap: counted in the planner; tests cover the cap.
- Time zones / DST for planned times: planner works in `LocalDateTime` + `TimeZone`; tests at DST
  edges.

## Rollback
Revert; Android's workers keep their own copies until group 2 lands.
