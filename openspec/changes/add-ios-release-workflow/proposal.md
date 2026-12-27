# Proposal: add-ios-release-workflow

## Why
Android ships to Play's beta track from one workflow (version bump, upload, tag, APK). iOS had no
pipeline: builds could only be archived and uploaded by hand from Xcode.

## What changes
- New `.github/workflows/app_store_release_to_testflight.yml` (macOS, newest stable Xcode):
  generates the project with XcodeGen, writes `GoogleService-Info.plist` and the App Store Connect
  API key from secrets, `xcodebuild archive` (Release) and `-exportArchive` with
  `iosApp/ExportOptions.plist` (`app-store-connect`, destination `upload`, team `H88LAZ86JC`),
  signing automatically in the cloud with the API key. The build lands in TestFlight for internal
  testers; App Review submission stays manual.
- Version: no bump. It builds the version in `version.properties` (decided 28 Dec): "Play Store -
  Release to Beta" bumps, uploads to Play, then calls this workflow with the released commit
  (`ios-testflight` job), so both stores ship the same version and build number (Android's
  versionCode). It can also be run by hand (`workflow_dispatch`, optional ref).
- Secrets: `APP_STORE_CONNECT_API_KEY_ID`, `APP_STORE_CONNECT_API_ISSUER_ID`,
  `APP_STORE_CONNECT_API_KEY_BASE64` (the .p8), `GOOGLE_SERVICE_INFO_PLIST_BASE64`.

## Decisions
- Xcode + API key, not fastlane: no certificate files, no match repo, no Ruby (28 Dec).
- TestFlight only; external groups and review submission by hand (28 Dec).
- Started automatically after the Android upload, as its own job: an iOS failure doesn't undo
  the Android release and can be re-run alone (28 Dec).

## Risks
- A build number can be uploaded once per version: re-running after an accepted upload fails
  until the next version. A failed upload can be re-run.
- Cloud-managed signing needs an API key with the Admin role.

## User-visible impact
None (release process).

## Rollback
Delete the workflow and the `ios-testflight` job.
