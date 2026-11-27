# Design: make-core-database-multiplatform

## Context

- **core:database after change 7:**
  - an Android library on Room 2.8.5 + KSP, with `AndroidSQLiteDriver`;
  - 12 entities, 7 DAOs (`BaseDao` + 6), 4 converters (`DateConverter`, `AccountTypeConverter`,
    `CategoryTypeConverter`, `TransactionTypeConverter`);
  - schema version 12, with schemas 1–12 in `core/database/schemas`;
  - 11 migrations on `SQLiteConnection`, their SQL pinned by `MigrationSqlTest` (JVM,
    `java.lang.reflect.Proxy` recorder, golden file in `src/test/resources`);
  - 11 instrumented migration tests plus `MigrationFullChainTest` (46 tests), driver-based
    `MigrationTestHelper`, schemas as `androidTest` assets.
- **Android-only imports in the code that becomes shared:** only `java.util.UUID` (6 calls).
  `android.*`, `java.io.File` and `runBlocking` sit in `KoinDatabaseModule` and
  `PendingDatabaseRestore`, which stay Android.
- **Users of Room outside core:database:**
  - core:data's `BackupRepositoryImpl` (`useWriterConnection`, `immediateTransaction`) and 5
    Robolectric tests (in-memory builder);
  - app's debug `DemoDataSeeder` (`clearAllTables()`, already inside `withContext`).
- **Room 3.0.3 (stable, 9 Sep 2026):**
  - group `androidx.room3`, package `androidx.room3`; KSP only; a `SQLiteDriver` is required;
  - DAO functions must be `suspend` or reactive (already true here);
  - `@ColumnTypeConverter(s)` instead of `@TypeConverter(s)`; `clearAllTables()` is `suspend`;
  - Gradle plugin `androidx.room3` with `room3 { schemaDirectory(...) }`;
  - for KMP: `@ConstructedBy` with an `expect object … : RoomDatabaseConstructor<…>` that the
    compiler implements, and `NativeSQLiteDriver` on iOS needs `-lsqlite3`.

## Goals / Non-Goals

**Goals:**
- One set of entities, DAOs and migrations compiled for Android and iOS.
- Android unchanged: same file, schema, identity hash, SQL and engine.
- A real database works on the iOS simulator, through the same DAOs.

**Non-Goals:**
- Schema changes, including the foreign-key indexes (separate change, decision 27 Nov).
- Koin on iOS, the smoke app using data, and backup/restore on iOS.
- Moving `PendingDatabaseRestore` to shared code.

## Decisions

### D1. Room 3 on Android first, KMP second, in one change
Group 1 changes only the Room version (package, annotations, plugin) while core:database is
still an Android library, and must be green (unit tests, instrumented tests, schemas unchanged)
before group 2 moves files. A failure in group 1 is then a Room 3 difference, and a failure in
group 2 is a KMP setup problem.

*Alternatives:*
- Two OpenSpec changes (8a/8b): more ceremony for the same checkpoints. Rejected 27 Nov.
- Both at once: a failing build mixes two causes. Rejected.

### D2. Schema and identity hash must not move
- Room stores the schema's identity hash in `room_master_table`, and refuses to open a file
  whose hash differs from the compiled one (unless a migration runs).
- Room 3 regenerates `schemas/…/12.json` when it compiles. Group 1 checks with
  `git diff core/database/schemas` that `identityHash` of every version is unchanged. Formatting
  differences in the JSON are acceptable and get committed.
- `MigrationFullChainTest` opens a version-1 database through every migration with Room 3, and
  the phone smoke test installs over the Room 2 build.

*Alternative:* trust the release notes. Rejected: a hash change would make every existing
user's database unopenable, the worst possible failure for this app.

### D3. Room plugin reworked for KMP modules
- `naveenapps.plugin.room` becomes the Room setup for a KMP module: it applies
  `com.google.devtools.ksp` and `androidx.room3`, sets `schemaDirectory("$projectDir/schemas")`,
  adds `room3-runtime` to `commonMain`, and adds `room3-compiler` to `kspAndroid`, `kspIosArm64`
  and `kspIosSimulatorArm64`.
  - In group 1, while core:database is still an Android library, the plugin adds the compiler to
    `ksp` instead. It picks the configuration by which Kotlin plugin is applied.
- core:data stops applying the plugin: it declares no Room annotations, so KSP isn't needed.
  It adds `room3-runtime` itself (it calls `useWriterConnection`/`immediateTransaction`).
- The schema directory and file layout stay `schemas/com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase/N.json`.

*Alternative:* configure Room directly in `core/database/build.gradle.kts`. It's only one module
today, but the convention plugin already exists and CLAUDE.md lists it. Rejected.

### D4. Source-set split
- **`commonMain`:**
  - `entity/`, `dao/`, `utils/` (converters), `ExpenseManagerDatabase.kt`,
    `DatabaseMigrations.kt`, `Migration1To2.kt`;
  - `ExpenseManagerDatabaseConstructor` (`expect object`, `@Suppress("KotlinNoActualForExpect")`);
  - `fun RoomDatabase.Builder<ExpenseManagerDatabase>.configure(driver: SQLiteDriver)`, which sets
    the driver, `Dispatchers.IO` and `ALL_MIGRATIONS`. Both platforms build through it, so the
    configuration can't drift.
- **`androidMain`:** `KoinDatabaseModule` (`Room.databaseBuilder<ExpenseManagerDatabase>(context, DATABASE_NAME).configure(AndroidSQLiteDriver())`)
  and `PendingDatabaseRestore`, logic unchanged.
- **`iosMain`:** `createExpenseManagerDatabase(directory: String = defaultDatabaseDirectory())`.
- `commonMain` depends on core:model, core:foundation, room3-runtime, `androidx.sqlite`
  (`api`, because core:data uses its types) and kotlinx-coroutines-core.

### D5. UUIDs through kotlin.uuid
`UUID.randomUUID().toString()` → `Uuid.random().toString()` (`@OptIn(ExperimentalUuidApi::class)`
where needed, as core:domain did in change 4). Both are random version 4 UUIDs, rendered as 36
lowercase hyphenated characters. The ids are only stored and compared as text, so existing rows
and new rows have the same shape.

### D6. iOS file location and driver
- `NativeSQLiteDriver` (`androidx.sqlite:sqlite-framework`'s iOS artifact): the system SQLite,
  so there's no bundled copy in the app (decision 27 Nov).
- Path: `<Application Support>/databases/expense_manager_database.db`.
  - The directory is created if it's missing.
  - Application Support isn't visible in the Files app, and it's included in the device's iCloud
    backup, like the settings files (decision 27 Nov).
- Room uses WAL on iOS too; the `-wal`/`-shm` files sit next to the database.
- iOS test binaries link `-lsqlite3` (set by the Room plugin for Kotlin/Native test binaries).
  The `:shared` framework will need the same flag once it depends on core:database (later step).

*Alternatives:* Documents (visible and deletable in the Files app); `BundledSQLiteDriver` (rejected
27 Nov for change 7, for the same reasons).

### D7. Golden SQL test in common code
- The recorder becomes a plain Kotlin `SQLiteConnection`/`SQLiteStatement` fake in `commonTest`.
  It has the same canned answers (count 1, `CANNED_COLUMNS` for `PRAGMA table_info`), the same
  `BIND:` and `QUERY:` lines, and calls it doesn't need throw.
- The iOS simulator can't read the repository's files, so a small Gradle task generates
  `MigrationSqlGolden.kt` (a raw-string `const val`, with `$` escaped) from
  `src/commonTest/resources/migration-sql.golden.txt` into a generated `commonTest` source
  directory. The test compares with that constant on both platforms.
- Recording (`-PrecordMigrationSql=true`) stays a JVM-only `androidHostTest` that writes the
  file.

*Alternative:* keep the test JVM-only. The migrations' Kotlin is common code, but running it on
iOS costs almost nothing and catches a Kotlin/Native difference in string handling. Chosen per
the 27 Nov answer.

### D8. Instrumented tests in the KMP module
- AGP 9's KMP library plugin runs device tests from `src/androidDeviceTest` once
  `withDeviceTest {}` is enabled on the Android target.
- The test runner is set there, and the `schemas` directory is added as assets for that source
  set.
- The task becomes `:core:database:connectedAndroidDeviceTest`; CLAUDE.md and the spec name it.

*Risk:* if the KMP plugin can't add assets to device tests, the migration tests can't find the
schema JSON. Mitigation, decided in group 2 if it happens: move the 12 instrumented test classes
to a small Android-only `:core:database-tests` module that depends on core:database. The tests
are unchanged either way. That's an architecture question, so I'll ask before doing it.

## Risks / Trade-offs

- **Room 3 changes the identity hash** → D2's `git diff` check in group 1 before anything else,
  plus `MigrationFullChainTest` and installing over the previous build.
- **`migrate` becomes `suspend` in Room 3** → the migrations keep whatever signature Room 3.0.3
  declares for Android and native, and the recorder calls them the same way (`runTest` if
  suspend). The SQL doesn't change, so the golden file doesn't change.
- **The Room 3 builder or `MigrationTestHelper` API differs from 2.8** (for example a reified
  `databaseBuilder<T>`) → adapt the call sites in group 1. The tests' assertions don't change.
- **Room 3.0.3 needs a newer `androidx.sqlite` than 2.6.2** → set `androidxSqlite` to the
  version Room resolves, checked with `:core:database:dependencies`. 2.6.2's WAL fix is in every
  later version.
- **KSP for three targets slows the build** → only core:database runs Room's KSP (core:data
  stops), and iOS KSP only runs for iOS tasks.
- **Device test assets in the KMP plugin** → D8's fallback, asked first.
- **`Dispatchers.IO` on iOS** → it's public on Kotlin/Native since kotlinx-coroutines 1.7; the
  iOS round-trip test runs through it.

## Migration Plan

1. Group 1: Room 3 on Android. Green: unit tests, instrumented tests, unchanged identity hashes.
2. Group 2: the KMP move. Green: Android build, host tests, device tests.
3. Group 3: iOS builder and tests, and CI. Green: `:core:database:allTests` on the simulator.
4. Docs, then final verification, including installing over the previous build on a phone.

**Rollback:** revert the change's commits. No data migration either way: the file, schema and
identity hash are the same under Room 2 and Room 3.

## Found while applying

- **Room 3 API (checked against the Room 3 source):** `Migration.migrate` and
  `MigrationTestHelper.createDatabase`/`runMigrationsAndValidate` are `suspend`; `@Relation`
  takes `parentColumns`/`entityColumns` arrays; the builders still accept `(context, Class, name)`.
  Room 3.0.3 needs `androidx.sqlite` 2.7.1. On Android-only builds `@ConstructedBy` is optional.
- **D2:** the schemas didn't change at all under Room 3 (not even formatting), so no identity hash
  moved.
- **D8 risk happened, and the fallback wasn't needed.** The Room 3 plugin copies schemas only into
  a classic `androidTest` component, and AGP's KMP device tests have no assets until Android
  resources are enabled. `naveenapps.plugin.room` now turns on `androidResources` for KMP modules
  with `src/androidDeviceTest` and adds `schemas/` to the device tests' assets. Separate test
  module not needed.
- **D7:** lint reads the generated golden constant's folder, so core:database's lint tasks depend on
  `generateMigrationSqlGolden` (Gradle 9's implicit-dependency check failed the build otherwise).
- The release baseline profile still lists Room 2 classes; regenerate it before the next release
  (roadmap follow-up).
