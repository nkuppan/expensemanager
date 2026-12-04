# settings-storage Specification

## Purpose

How the app's settings and small state are stored: Jetpack DataStore Preferences files whose
names, keys and value types never change (so every update keeps the user's settings), store
classes shared between Android and iOS, and stored JSON values that stay readable in both
directions. Established by change make-core-datastore-multiplatform (Phase 2).

## Requirements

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

### Requirement: Store classes are shared code
The settings store classes SHALL live in core:datastore's `commonMain` and work on any
`DataStore<Preferences>`. Each platform SHALL only decide where the file is: Android through
`Context.preferencesDataStore`, and iOS under Application Support/datastore/.

#### Scenario: Round trip on both platforms
- **WHEN** core:datastore's `commonTest` sets and reads every store value through a file-backed DataStore
- **THEN** every value reads back as set, and unset values give their defaults, under both `testAndroidHostTest` and `iosSimulatorArm64Test`

### Requirement: Insight history format is compatible
The insight history SHALL stay a JSON array of objects with `kind`, `title`, `message` and
`postedAt`, newest first, at most 50 entries. Entries that can't be read SHALL be skipped, not
fail the whole list.

#### Scenario: History written by the previous version
- **WHEN** a history string written with org.json (including one broken entry) is read by the new code
- **THEN** every readable entry comes back with the same values and order, and the broken one is skipped

#### Scenario: History read by the previous version
- **WHEN** a history written by the new code is read with the previous org.json code
- **THEN** it gets the same entries and values
