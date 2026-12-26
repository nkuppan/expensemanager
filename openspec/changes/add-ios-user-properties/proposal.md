# Proposal: add-ios-user-properties

## Why
Follow-up of add-ios-firebase: iOS sends events but no user properties, so iOS events can't be
split by behaviour (reminder on, has a budget, accounts, …) as Android's are.

## What changes
- `UserPropertiesTracker` moves from `:app` to `:appshell` commonMain unchanged in what it sends
  (the same names, buckets and choices; never money or names). What only the platform knows is
  behind `UserPropertiesPlatform`: notification permission, a placed widget, the app's language.
- Android: `AndroidUserPropertiesPlatform` (NotificationManagerCompat, Glance, AppCompatDelegate),
  the code that was in the tracker. `UserPropertiesBucketsTest` stays as it is.
- iOS: `IosUserPropertiesPlatform` (notification settings; no widget, so `widget_placed` isn't
  set; the language picked in Settings → the app, else `system`) and `IosUserPropertiesRunner`,
  started with the platform services and refreshed when the app comes to the front.

## User-visible impact
None.

## Impact
appshell (tracker), app (Android platform answers, DI), shared (iOS answers, runner).

## Rollback
Revert; no stored data.
