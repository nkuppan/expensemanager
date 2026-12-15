# Tasks: make-core-database-multiplatform

## 1. Room 3 on Android (design D1–D3)

- [x] 1.1 `gradle/libs.versions.toml`: `room3 = "3.0.3"` with `room3-runtime`, `room3-compiler`, `room3-testing` and the `androidx.room3` plugin (plus its Gradle plugin artifact for build-logic); remove the five `room*` Room 2 entries; set `androidxSqlite` to the version Room 3.0.3 resolves (check with `./gradlew :core:database:dependencies --configuration debugRuntimeClasspath`)
- [x] 1.2 `AndroidRoomPlugin`: apply `androidx.room3` with `schemaDirectory("$projectDir/schemas")`, runtime in `implementation`, compiler in `ksp`; core:database drops the `room.schemaLocation` KSP argument
- [x] 1.3 core:database: `androidx.room` → `androidx.room3` imports; `@ColumnTypeConverter`/`@ColumnTypeConverters`; Room 3 builder API in `KoinDatabaseModule`; migrations keep Room 3's `migrate` signature
- [x] 1.4 core:data: drop `naveenapps.plugin.room`, add `room3-runtime`; `BackupRepositoryImpl` and the 5 Robolectric tests on Room 3; app: `debugImplementation` of `room3-runtime`, `DemoDataSeeder` imports
- [x] 1.5 Instrumented tests: `room3-testing`'s `MigrationTestHelper`; assertions unchanged
- [x] 1.6 Verify: `./gradlew :core:database:testDebugUnitTest :core:data:testDebugUnitTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green, `MigrationSqlTest` passes against the unchanged golden file, and `git diff core/database/schemas | grep identityHash` prints nothing
- [x] 1.7 Verify: `./gradlew :core:database:connectedDebugAndroidTest >> build-log.txt 2>&1` (device connected): 46 tests pass

## 2. core:database to Kotlin Multiplatform (design D3, D4, D5, D7, D8)

- [x] 2.1 `AndroidRoomPlugin` for KMP modules: Room 3 runtime in `commonMain`, compiler in `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64` (the group-1 `ksp` path kept for Android-only modules)
- [x] 2.2 `core/database/build.gradle.kts`: `naveenapps.plugin.kmp.library` + `naveenapps.plugin.room`; dependencies per D4 (core:foundation instead of core:common); `withDeviceTest {}` with the test runner and the schemas as assets
- [x] 2.3 Move sources with `git mv`: shared code to `src/commonMain`, `KoinDatabaseModule` and `PendingDatabaseRestore` to `src/androidMain`, manifest per the KMP plugin; `ExpenseManagerDatabaseConstructor` and `@ConstructedBy`; the shared `configure(driver)` builder step
- [x] 2.4 `UUID.randomUUID()` → `Uuid.random()` in `TransactionDao` and `BudgetDao`
- [x] 2.5 Tests: `src/test` → `src/androidHostTest`; `src/androidTest` → `src/androidDeviceTest`; the recorder rewritten as a common `SQLiteConnection` fake and `MigrationSqlTest` moved to `commonTest`, with the generated `MigrationSqlGolden.kt` (golden file moves to `src/commonTest/resources`, content unchanged); the recording run stays in `androidHostTest`
- [x] 2.6 Verify: `./gradlew :core:database:allTests :core:data:testDebugUnitTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green (Android host only if the iOS targets don't compile yet, which group 3 finishes); the golden file is unchanged
- [x] 2.7 Verify: `./gradlew :core:database:connectedAndroidDeviceTest >> build-log.txt 2>&1`: the same 46 tests pass (if the schemas can't be device-test assets, stop and ask about D8's fallback)

## 3. iOS (design D6, D7)

- [x] 3.1 `iosMain`: `createExpenseManagerDatabase(directory)` with `NativeSQLiteDriver`, Application Support/databases/, directory created; the Room plugin links `-lsqlite3` into Kotlin/Native test binaries
- [x] 3.2 `iosTest`: `DatabaseRoundTripTest` on a temporary directory: insert account, category and transaction; read back through DAO `suspend` and `Flow` functions; `Instant` values unchanged; deleting an account cascades as on Android; reopening the file keeps the data at version 12
- [x] 3.3 `.github/workflows/build.yml`: `:core:database:allTests` in `shared-ios`
- [x] 3.4 Verify: `./gradlew :core:database:allTests > build-log.txt 2>&1` on the Mac: `MigrationSqlTest` and `DatabaseRoundTripTest` pass on `iosSimulatorArm64`, `MigrationSqlTest` on the Android host

## 4. Docs

- [x] 4.1 CLAUDE.md: Room 3 and KMP in the Database section (source sets, `@ConstructedBy`, drivers per platform, iOS location, `connectedAndroidDeviceTest`), the commands list, the core:database module entry, the plugin description
- [x] 4.2 Update `claude/kmp-migration-roadmap.md`

## 5. Final verification

- [x] 5.1 Full Android build: `./gradlew assembleDebug test lintDebug spotlessCheck > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 5.2 Instrumented: `./gradlew :core:database:connectedAndroidDeviceTest >> build-log.txt 2>&1` passes (46 tests)
- [x] 5.3 iOS: `./gradlew :core:foundation:allTests :core:model:allTests :core:repository:allTests :core:domain:allTests :core:datastore:allTests :core:database:allTests :shared:allTests >> build-log.txt 2>&1` passes
- [x] 5.4 Smoke test on an Android device, installing over the previous (Room 2) build: all data present; add, edit and delete a transaction (lists and dashboard update at once); make a backup, change data, restore it; restore a backup made by the previous build
- [x] 5.5 `openspec validate make-core-database-multiplatform --strict` passes; then archive the change
