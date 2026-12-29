# database-storage Specification

## Purpose

How the app's Room database is stored, opened, migrated, backed up and restored: one stable
file and schema version, Room on the platform SQLite through a `SQLiteDriver` (no SupportSQLite
on the Room database), hand-written migrations on `SQLiteConnection` whose SQL is pinned by a
golden file, and consistent backup snapshots in an unchanged format. Established by change
move-database-to-sqlite-driver (Phase 2).

## Requirements

### Requirement: Database file and version are stable
The app's database SHALL be the SQLite file `expense_manager_database.db` at schema version
`DATABASE_VERSION` (12), with Room's exported schemas in `core/database/schemas`. Any schema change SHALL
bump the version and add a hand-written migration with an instrumented test; destructive or
automatic migrations SHALL NOT be used.

#### Scenario: Opening after an update
- **WHEN** a database created by the previous build is opened by the new build
- **THEN** it opens without migration errors and every row reads back unchanged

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

### Requirement: Backup snapshots are consistent and unchanged in format
A backup SHALL contain the database file read after a WAL checkpoint while no writer can change
it, in the same archive format as before. A backup whose schema version is newer than
`DATABASE_VERSION`, or older than the oldest restorable version, SHALL be rejected.

#### Scenario: Backup and restore on the new build
- **WHEN** a backup is made on the new build, data is changed, and the backup is restored
- **THEN** the data is back exactly as it was when the backup was made

#### Scenario: Backup from the previous build
- **WHEN** a backup made by the previous build is restored on the new build
- **THEN** it restores, and every transaction, account, category, budget and debt entry is present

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

### Requirement: Foreign-key columns are indexed
Every column that is a foreign key in the schema SHALL be covered by an index, so cascading
deletes and lookups by the parent id don't scan the table. Schema version 13 SHALL add the
indexes for the budget link tables through an index-only migration that leaves every row
unchanged.

#### Scenario: Migration 12 to 13 adds the indexes
- **WHEN** `Migration12To13Test` migrates a version-12 database with budget links to version 13 with `MIGRATION_12_13`
- **THEN** `runMigrationsAndValidate` accepts the schema, `PRAGMA index_list` shows the four new indexes, every link row is unchanged, and deleting a budget, a category or an account still removes its link rows

#### Scenario: Queries use the indexes
- **WHEN** `EXPLAIN QUERY PLAN` runs for a lookup by `budget_id`, `category_id` or `account_id` in the link tables after the migration
- **THEN** the plan uses the matching index instead of scanning the table

#### Scenario: No Room warnings
- **WHEN** core:database is compiled (`kspAndroid` and both iOS targets)
- **THEN** Room's compiler reports no warnings

### Requirement: DAO list queries never return null
DAO functions that return a list SHALL declare a non-null list (`List<T>` or `Flow<List<T>>`):
Room returns an empty list when there are no rows.

#### Scenario: Empty table
- **WHEN** `DatabaseRoundTripTest` reads a `Flow` list query on an empty table
- **THEN** it receives an empty list, and the code needs no null handling to read it

### Requirement: Tag tables
Schema version 14 SHALL add `tag` and `transaction_tag`, with an index on each foreign-key column and
cascading deletes from both sides, and SHALL NOT change any existing row.

#### Scenario: Migration 13 to 14
- **WHEN** `Migration13To14Test` migrates a version-13 database with transactions to version 14 with `MIGRATION_13_14`
- **THEN** the schema matches `14.json`, the tag tables are empty and the other tables are unchanged
