## MODIFIED Requirements

### Requirement: Room uses the platform SQLite through a driver
Room 3 (`androidx.room3`) SHALL be built with each platform's own SQLite through a `SQLiteDriver`:
`AndroidSQLiteDriver` (the framework SQLite) on Android and `NativeSQLiteDriver` (the system
SQLite) on iOS. Both platforms SHALL configure the builder through one shared function, so the
driver context and migrations are the same. Code outside core:database SHALL NOT use `openHelper`
or SupportSQLite APIs on the Room database.

#### Scenario: No SupportSQLite on the Room database
- **WHEN** the app's main and test sources are searched for `openHelper` and `SupportSQLiteDatabase`
- **THEN** there are no matches outside `PendingDatabaseRestore` (which validates a staged backup file, not the Room database)

#### Scenario: No Room 2 left
- **WHEN** the build files, version catalog and sources are searched for `androidx.room:` and `import androidx.room.`
- **THEN** there are no matches

### Requirement: Migrations run on SQLiteConnection with unchanged SQL
Every migration SHALL implement Room 3's `migrate(SQLiteConnection)`. The SQL each migration
executes SHALL stay exactly as recorded in `migration-sql.golden.txt`, unless a change
deliberately updates the golden file. The golden check SHALL run on the JVM and on the iOS
simulator.

#### Scenario: Migration SQL pinned
- **WHEN** `MigrationSqlTest` runs every migration against a recording connection through `./gradlew :core:database:allTests`
- **THEN** the executed statements equal the golden file, in order, on the Android host and on `iosSimulatorArm64`

#### Scenario: Every migration still verified on a device
- **WHEN** `./gradlew :core:database:connectedAndroidDeviceTest` runs
- **THEN** all 11 migration tests and the full-chain test pass with Room 3's driver-based helper

## ADDED Requirements

### Requirement: Room 3 opens databases written by Room 2
The move to Room 3 SHALL NOT change the exported schema's identity hash for any version, so a
database file written by a Room 2 build opens under Room 3 without a migration, and a Room 2
build opens a file written by Room 3.

#### Scenario: Identity hashes unchanged
- **WHEN** `git diff core/database/schemas` is checked after Room 3 regenerates the schemas
- **THEN** no `identityHash` value differs

#### Scenario: Installing over the Room 2 build
- **WHEN** the new build is installed over the previous build on a device with data
- **THEN** the app opens, and every transaction, account, category, budget and debt entry is present

### Requirement: iOS database file
On iOS the database SHALL be the file `expense_manager_database.db` in
`<Application Support>/databases/`, created at schema version `DATABASE_VERSION` on first use,
through the same entities and DAOs as Android.

#### Scenario: Round trip on the iOS simulator
- **WHEN** `DatabaseRoundTripTest` inserts an account, a category and a transaction in a new database and reads them back through the DAOs, then reopens the file
- **THEN** every value, including `Instant` dates, reads back unchanged, a `Flow` query emits the new rows, deleting the account cascades as on Android, and the reopened file is at version 12
