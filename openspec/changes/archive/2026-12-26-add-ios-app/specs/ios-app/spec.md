## ADDED Requirements

### Requirement: The iOS app is the shared app
The iOS app SHALL show only the shared Compose app (`SharedScreens.app()`), carry the same version
as `version.properties`, declare its privacy manifest and usage texts, and exclude the device-local
settings file from iCloud device backups.

#### Scenario: Version matches Android
- **WHEN** the version task runs and the app is built
- **THEN** the app's `CFBundleShortVersionString` equals `versionName` in `version.properties`

#### Scenario: Device-local store excluded from backup
- **WHEN** `IosBackupExclusionTest` runs on the simulator after `SharedApp.start()`
- **THEN** the device-local preferences file has `isExcludedFromBackup` set and the main settings
  file does not
