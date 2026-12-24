# Proposal: make-reminder-multiplatform

## Why
`feature:reminder` was an Android library tied to the concrete `NotificationScheduler` (WorkManager/AlarmManager). Moving it to Kotlin Multiplatform lets iOS reuse the screen once it has a scheduler.

## What changes
- `ReminderScheduler` interface in core:repository (`setReminder`, `cancelReminder`, `scheduleUpcomingAlert`, `cancelUpcomingAlert`, `reminderHealth`); `NotificationScheduler` implements it and `NotificationModule` binds it.
- `ReminderBlock` and `ReminderHealth` move from core:notification to core:model (same names, same values).
- feature:reminder becomes a KMP module: content, state, actions, view model and strings in `commonMain`; permission glue, settings intents and previews in `androidMain`; an iOS actual of the platform piece.
- No change to behaviour, stored settings or analytics.
