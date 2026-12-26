# Proposal: add-ios-notification-taps

## Why
Follow-up of add-ios-notifications: tapping a notification on iOS only opens the app. On Android
the reminder opens the add-transaction form and the others open their screen (`AppOpenSource`,
`EXTRA_OPEN_SOURCE`), and the open is counted by source in analytics.

## What changes
- What a tap does stays Android's (checked 25 Dec in `MainActivity`/`AppOpenSource`): the daily
  reminder opens the add-transaction form (quick add) and logs `reminder_opened` and
  `quick_add_opened`; every other notification just opens the app, its kind kept as the
  `app_opened` source (`weekly_summary`, `budget_alert`, `upcoming_payment`; debt due shares
  `upcoming_payment`, its channel on Android).
- `NotificationOpenSource` moves to core:notification commonMain (same package and values) with a
  shared `notificationTapFor(kind)`: source plus whether it opens quick add.
- iOS: each request carries its kind in `userInfo`; the scheduler's notification-centre delegate
  implements `didReceiveNotificationResponse` and publishes the tap; `SharedScreens.app()` opens
  quick add once the `NavHost` has a destination (as Android's `MainScreen` does), also on a cold
  start from the tap.
## User-visible impact
iOS: tapping a notification opens its screen. Android: none.

## Not in this change
Notification action buttons (Android's quick log).

## Impact
core:notification (commonMain mapping, iOS delegate), app (`AppOpenSource` uses the mapping),
shared (`SharedApp` passes the navigator).

## Rollback
Revert; no data.
