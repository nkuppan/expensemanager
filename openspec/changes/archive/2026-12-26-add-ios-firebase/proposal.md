# Proposal: add-ios-firebase

## Why
Parity plan step 5 (decided 27 Nov: Firebase iOS SDKs behind the existing interfaces, no KMP
wrapper). On iOS analytics is dropped, crashes aren't reported and Remote Config isn't read.

## What changes
- Firebase iOS SDK (Analytics, Crashlytics, Remote Config) added to `iosApp` through Swift Package
  Manager in `project.yml`; `FirebaseApp.configure()` at launch; `GoogleService-Info.plist`
  provided like Android's `google-services.json` (not committed; CI secret).
- Kotlin defines small bridge interfaces (`IosAnalyticsBridge`, `IosCrashBridge`,
  `IosRemoteConfigBridge`, plain values only); Swift implements them and passes them to
  `SharedApp.start(bridges)`.
- `IosAnalyticsRepository` (replacing the placeholder) applies the shared `AnalyticsPrivacy`
  filter before the bridge: **no money data**, as on Android. `FirebaseSettingsRepository` and
  `didCrashOnPreviousExecution` read through the bridges.
- Crashlytics dSYM upload as a build phase.

## User-visible impact
None (analytics and crash reports on iOS; same events and privacy rules).

## Not in this change
Push notifications (FCM), Analytics consent screen changes.

## Impact
shared (bridges, `SharedApp.start`), core:data (iOS analytics and settings repositories),
core:repository (none), iosApp (SPM, launch code, build phase), CI (secret for the plist).

## Rollback
Revert; no stored data.
