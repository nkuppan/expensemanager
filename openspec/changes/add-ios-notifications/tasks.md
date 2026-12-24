# Tasks: add-ios-notifications

## 1. Shared rules (D1, D5)
- [x] 1.1 core:notification to KMP (Android code unchanged in androidMain); strings copied to composeResources; `NotificationStringsParityTest`
- [x] 1.2 `NotificationPlanner` + `PlannedNotification` (commonMain) with tests (DST, cap, skip-today)
- [x] 1.3 Android workers use the planner; outputs pinned; verify Android build and tests

## 2. iOS scheduler (D2, D3, D4)
- [x] 2.0 `FeedbackRepositoryImpl` to commonMain (platform facts behind `AppInstallInfo`): iOS keeps the last active day and the sent budget alerts on disk
- [x] 2.1 `IosNotificationScheduler` (`ReminderScheduler`, `BudgetAlertTrigger`) replaces the placeholders
- [x] 2.2 Re-plan on start, foreground, saves and setting changes; recurring processed on start
- [x] 2.3 iOS tests: planned set, cap, replace on re-plan

## 3. Permission (D6)
- [x] 3.1 `NotificationPermission` expect/actual; onboarding, primer, banner, checklist, Reminder screen
- [x] 3.2 Reminder screen shared where possible; `ReminderScreen` route to `SHARED_ROUTES`

## 4. Final verification
- [ ] 4.1 Full Android build and tests; bundleRelease
- [ ] 4.2 Phone: every notification as before
- [ ] 4.3 Simulator: the spec scenarios; denied permission opens Settings
- [ ] 4.4 `openspec validate --strict`; archive
