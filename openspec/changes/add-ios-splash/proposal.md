# Proposal: add-ios-splash

## Why
On iOS the launch screen was a near-white colour, then the window stayed white until the first
screen was drawn. Android shows its splash (the launcher icon's wallet on #22C97A) until the
first-run state and the date and time formats are loaded. Found with it: iOS never loaded the date
and time formats (`DateTimeDisplaySettings.bind` ran only in Android's `AppInitializer`), so
Settings → Date format / Time format had no effect on iOS.

## What changes
- Launch screen: `LaunchBackground` = #22C97A (light and dark, as Android) and `LaunchIcon`, the
  adaptive icon's foreground rendered at 240 pt (Android 12+'s splash icon size), @1x/@2x/@3x.
- `SwiftUI` `SplashView` (the same two assets) stays over the app until
  `SharedScreens.app(onReady)` reports the first screen drawn, then fades out in 0.2 s.
- `SharedApp` binds `DateTimeDisplaySettings` to the settings file when the graph starts (in the
  settings files' scope, cancelled by `stop()`); the first screen waits for it, at most 500 ms.

## User-visible impact
iOS: the Android splash at launch; the date and time format settings work. Android: none.

## Impact
iosApp (assets, launch screen, `SplashView`), shared (`SharedScreens`, `SharedApp`).

## Rollback
Revert; no stored data.
