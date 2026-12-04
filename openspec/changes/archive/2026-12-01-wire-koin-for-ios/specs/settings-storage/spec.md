## MODIFIED Requirements

### Requirement: Settings files and keys stay stable
On Android, every settings store except the device-local and auto-backup stores SHALL be stored
in `files/datastore/expense_manager_settings.preferences_pb` (backed up), and those two in
`files/datastore/expense_manager_device_local.preferences_pb` (never backed up), with the same key
names, value types and defaults as before. A user's settings SHALL survive any update.

#### Scenario: Updating over the previous build
- **WHEN** the theme, currency and a custom date range are set in the previous build and the new build is installed over it
- **THEN** the new build shows the same theme, currency and date range

#### Scenario: Store files are pinned
- **WHEN** `StoreFilesTest` writes a marker through every store with the app's Koin modules
- **THEN** each marker is in the file named above for that store, and none is in `expense_manager_app_data_store` (unused since 1.3.7, still in the backup rules)

#### Scenario: Backup rules still match
- **WHEN** the Android backup rules are compared with the files the stores use
- **THEN** `backup_rules.xml` and `data_extraction_rules.xml` name the backed-up files and exclude the device-local one, as before
