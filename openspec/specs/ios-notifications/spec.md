# ios-notifications Specification

## Purpose

What iOS notifications do when they are tapped, so they behave as on Android: the daily reminder opens
the add-transaction form, the other notifications open the app, and the tap is reported with the
same source values on both platforms.

## Requirements

### Requirement: Tapping a notification does what it does on Android
On both platforms a tapped daily reminder SHALL open the add-transaction form; any other
notification SHALL open the app; the tap's source SHALL use the same values on both platforms.

#### Scenario: Shared mapping
- **WHEN** `NotificationTapTest` runs on the JVM and the iOS simulator
- **THEN** the reminder opens quick add with source `reminder`, and weekly summary, budget alert,
  upcoming and debt due open the app with `weekly_summary`, `budget_alert`, `upcoming_payment`
  and `upcoming_payment`

#### Scenario: Cold start from the reminder
- **WHEN** the app is closed and the daily reminder is tapped on the simulator
- **THEN** the app opens on the new-transaction form
