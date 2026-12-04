# Proposal: make-core-database-multiplatform

## Why

Change 7 moved Room onto the `SQLiteDriver` APIs on Android (Google's first step of the
2.x → 3.0 migration). core:database is still an Android-only module on Room 2.8.5, so the
entities, DAOs and migrations can't be used from iOS. Decision 27 Nov: change 8 moves to
Room 3 (`androidx.room3`) and Kotlin Multiplatform together.

Room 3 is the version Google develops: Room 2.x is in maintenance mode. Room 3 is KMP-first,
KSP-only, driver-only (no SupportSQLite), and requires DAO functions to be `suspend` or reactive.
The code already meets almost all of that after change 7:
- every DAO function is `suspend` or returns `Flow`;
- migrations implement `migrate(SQLiteConnection)`;
- dates are `kotlin.time.Instant`, and the converters are pure Kotlin.

The Android ties left in core:database's shared part are small:
- `java.util.UUID` in `TransactionDao` (2 places) and `BudgetDao` (4);
- the `core:common` dependency (only core:foundation's date helpers are used, through it).

The rest is Android by nature and stays in `androidMain`:
- the Koin module (`Context`, `runBlocking` restore check);
- `PendingDatabaseRestore` (`java.io.File`, `android.database.sqlite`, `android.util.Log`).

## What Changes

The change is applied in three checkpoints (decision 27 Nov: one change, staged groups).

- **Room 2.8.5 → Room 3.0.3, Android only first (group 1).**
  - Package `androidx.room` → `androidx.room3` in core:database, core:data (`BackupRepositoryImpl`
    and 5 Robolectric tests) and app (`DemoDataSeeder`).
  - `@TypeConverter`/`@TypeConverters` → `@ColumnTypeConverter`/`@ColumnTypeConverters`.
  - `room-ktx` is dropped (Room 3 has none); `room3-testing` replaces `room-testing`.
  - The Room 3 Gradle plugin (`androidx.room3`, `schemaDirectory`) replaces the
    `room.schemaLocation` KSP argument.
  - Schema version stays 12. The exported schema JSON and its identity hash must not change, so
    databases written by Room 2 open under Room 3 without migration.
- **core:database becomes Kotlin Multiplatform (group 2).**
  - Built with `naveenapps.plugin.kmp.library`; `naveenapps.plugin.room` is reworked for KMP
    modules (KSP for `android`, `iosArm64`, `iosSimulatorArm64`; Room 3 runtime in `commonMain`).
  - `commonMain`:
    - entities, DAOs, converters, `ExpenseManagerDatabase`, `DATABASE_NAME`/`DATABASE_VERSION`,
      `ALL_MIGRATIONS`;
    - `@ConstructedBy(ExpenseManagerDatabaseConstructor::class)` with the `expect object`;
    - one shared builder setup (driver, I/O context, migrations).
  - `androidMain`: `KoinDatabaseModule` (still `AndroidSQLiteDriver`, same file) and
    `PendingDatabaseRestore`, unchanged.
  - `java.util.UUID.randomUUID()` → `kotlin.uuid.Uuid.random()`. Both produce random version 4
    UUIDs as lowercase hyphenated text.
  - Depends on core:foundation directly instead of core:common.
  - Tests: `src/test` → `src/androidHostTest`; the instrumented tests → `src/androidDeviceTest`,
    with the same assertions.
  - The SQL golden test moves to `commonTest`, with a pure Kotlin recording connection.
- **iOS (group 3).**
  - `iosMain`: `createExpenseManagerDatabase()`, which uses `NativeSQLiteDriver` (the system
    SQLite, decision 27 Nov). The file goes under Application Support/databases/ (decision 27
    Nov). iOS test binaries link `-lsqlite3`.
  - `iosTest`: a round-trip test on a real database file (insert and read through the DAOs,
    `Flow` updates, dates, foreign-key cascade).
  - The golden SQL test runs on the iOS simulator too.
  - The migration tests stay Android-only (decision 27 Nov). A new iOS install starts at
    version 12, so the old migrations never run there; the golden test covers their SQL on iOS.
  - `:core:database:allTests` is added to the `shared-ios` CI job.
  - Not in this change: Koin on iOS and the smoke app using the database. They belong to the
    later "Koin wiring for iOS" step.

User-visible impact: none. Same file, schema, data and SQLite engine on Android.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `database-storage`:
  - Room 3 on each platform's own SQLite;
  - the iOS database location;
  - Room 3 opens Room 2's files;
  - the golden SQL test runs on iOS too;
  - the instrumented test task's name changes.
- `shared-code-boundaries`: core:database joins the shared modules.
- `kmp-build`: CI's `shared-ios` job lists every shared module, including core:datastore and
  core:database.

## Impact

- **core/database:** build file; sources move to `src/commonMain`, `src/androidMain`, `src/iosMain`;
  tests to `src/commonTest`, `src/androidHostTest`, `src/androidDeviceTest`, `src/iosTest`; the
  `schemas/` directory stays where it is.
- **build-logic:** `AndroidRoomPlugin` (KMP + Room 3); the Room 3 Gradle plugin on its classpath.
- **gradle/libs.versions.toml:**
  - `room3` 3.0.3: runtime, compiler, testing and the Gradle plugin;
  - `room`, `room-ktx`, `room-runtime`, `room-compiler` and `room-testing` are removed;
  - `androidxSqlite` is aligned with what Room 3.0.3 requires.
- **core/data:** `BackupRepositoryImpl` and 5 tests (imports and the Room 3 builder API). It no
  longer applies the Room plugin; it only needs the runtime.
- **app:** `debugImplementation` of the Room 3 runtime; `DemoDataSeeder` imports.
- **CI:** `.github/workflows/build.yml`, where `shared-ios` adds `:core:database:allTests`.
- **Docs:** CLAUDE.md (Database section, commands, module list) and the roadmap.
- **Not in scope:**
  - the foreign-key indexes behind Room's KSP warnings (decision 27 Nov: a separate change with
    migration 12→13);
  - iOS Koin wiring;
  - cross-platform backup and restore;
  - core:data.

**Rollback:** revert this change's commits on `feature/kmp-migration`. The schema and file are
unchanged, so a Room 2 build opens a file the Room 3 build wrote (same identity hash).
