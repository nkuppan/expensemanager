## ADDED Requirements

### Requirement: iOS builds are released to TestFlight from CI
A workflow SHALL build the iOS app in Release for the version in `version.properties`, sign it
with the App Store Connect API key and upload it to App Store Connect for TestFlight, without
bumping the version. The Android beta release SHALL start it with the released commit, so both
stores ship the same version and build number.

#### Scenario: Manual run
- **WHEN** "App Store - Release to TestFlight" runs on `main`
- **THEN** a build with the version and build number of `version.properties` appears in TestFlight

#### Scenario: Release to beta
- **WHEN** "Play Store - Release to Beta" uploads a new version to Play
- **THEN** the same commit is built and uploaded to TestFlight in its own job
