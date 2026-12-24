## ADDED Requirements

### Requirement: iOS delivers the app's reminders and alerts
On iOS the daily reminder, upcoming bill and debt-due heads-ups, weekly summary and budget alerts
SHALL be delivered as local notifications planned ahead by the shared `NotificationPlanner`, with
the same text and rules as on Android.

#### Scenario: Daily reminder skips a logged day
- **WHEN** the reminder is on for 20:00 and an expense is saved at 18:00
- **THEN** no reminder is shown today and tomorrow's is still pending

#### Scenario: Budget alert after a save
- **WHEN** a save takes a monthly budget from 70 % to 85 %
- **THEN** one "80 %" alert is posted and the same budget does not alert again this month

### Requirement: Android keeps its timing and text
Android SHALL keep WorkManager and its exact alarm; its notifications SHALL have the same text in
all 16 languages as before.

#### Scenario: Parity test
- **WHEN** the planner parity tests run
- **THEN** every notification text equals the current Android output
