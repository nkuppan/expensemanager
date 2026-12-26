# Proposal: add-ios-app

## Why
Parity plan step 6 and Phase 3's last item: the throwaway SwiftUI smoke app (receipt and data
tabs plus the shared app) is replaced by the real iOS app for the App Store.

## What changes
- `iosApp/project.yml` becomes the real app target "Expense Manager": bundle id
  `com.naveenapps.expensemanager`, iOS 16+, iPhone and iPad (iPad in every orientation), version
  and build number from `version.properties` (stamped into the built Info.plist), the shared app as the only screen
  (`SharedScreens.app()` in a `UIViewControllerRepresentable`), launch screen, app icon set.
- Info.plist: usage texts (camera, Face ID), file sharing keys, BG task id, localisations (16).
- Privacy manifest (`PrivacyInfo.xcprivacy`): required-reason APIs used (file timestamps,
  UserDefaults, disk space if used), no tracking; data types for Firebase Analytics/Crashlytics.
- iCloud device-backup rules: the device-local settings file is excluded (`isExcludedFromBackup`),
  as Android's backup rules exclude it; the main settings, database and photos are included.
- iOS status bar follows the theme (`SystemBarsEffect` iOS actual).
- The share text uses the App Store link; `APP_STORE_ID` set once the listing exists.
- The smoke app's receipt and data tabs and `SmokeData` are removed.
- CI: the `shared-ios` job also builds the app (`xcodebuild … build`, no signing).

## User-visible impact
iOS: the real app. Android: none.

## Not in this change
App Store submission itself (manual), WidgetKit (later, if decided), an iPad-specific layout.

## Impact
iosApp (target, plist, assets, privacy manifest), shared (`SmokeData` removed, backup exclusion
on start), core:designsystem (iOS `SystemBarsEffect`), feature:dashboard / feature:settings (store
link), build (version task), CI.

## Rollback
Revert; the smoke app comes back. No stored data changes.
