# Design: add-ios-app

## Decisions
### D1. Same bundle id family
`com.naveenapps.expensemanager` for the App Store app. *Alternative:* a new id — lost: matches the
Android package and the analytics project. Confirm availability in App Store Connect before 2.1.

### D2. Version from `version.properties`
One version for both stores; a post-build step reads `version.properties` and stamps
`CFBundleShortVersionString` (the version name) and `CFBundleVersion` (Android's versionCode,
1.4.40 → 1004040) into the built Info.plist, before signing. *Alternatives:* a Gradle task writing
an xcconfig — lost: Xcode reads build settings before the pre-build step runs, so the first build
after a bump would carry the old version; versions set in Xcode by hand — lost: drift.

### D3. Keep XcodeGen
The project stays generated (decided in change 5). *Alternative:* commit the `.xcodeproj` — lost:
merge conflicts.

### D5. iPhone and iPad (decided 26 Dec)
`TARGETED_DEVICE_FAMILY = 1,2`. iPad supports every orientation (needed for Split View); the
phone layout fills the screen until an iPad layout is designed. iPhone stays portrait, as Android.
App Review needs iPad screenshots.

### D6. Icon from the Android launcher icon
The 1024 px icon is rendered from the adaptive icon's vectors (gradient background, wallet
foreground), framed like the Play Store icon; opaque, iOS rounds the corners.

### D7. Device-local settings out of iCloud backup
The device-local file moves to `datastore/device-local/`, a folder marked
`NSURLIsExcludedFromBackupKey`: DataStore replaces the file on each write, which would drop a
mark on the file. No iOS install has shipped, so nothing needs moving.

### D4. Smoke tabs removed
The data and receipt tabs were for Phase 1–2 checks; the shared tests cover them now. `SmokeData`
moves to the iOS tests as `TestData` (the graph tests use it); `ReceiptReader` and
`SharedScreens.transactionForm` are removed (the receipt parser's own tests stay in core:domain).

## Risks
- App Review rejects for missing privacy details → privacy manifest and App Privacy answers
  written from the same list (no money data collected; analytics only).
- Framework size → measure the IPA; check icons-extended is stripped (open follow-up).
- Version task not run before Xcode → the pre-build step runs it with the framework task.

## Migration and rollback
No data; revert restores the smoke app.
