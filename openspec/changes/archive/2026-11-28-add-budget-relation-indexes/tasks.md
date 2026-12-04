# Tasks: add-budget-relation-indexes

## 1. Indexes and migration 12→13 (design D1–D3)

- [x] 1.1 `BudgetCategoryEntity`: `indices = [Index(value = ["budget_id"]), Index(value = ["category_id"])]`; `BudgetAccountEntity`: `budget_id` and `account_id`
- [x] 1.2 `DATABASE_VERSION = 13`; `MIGRATION_12_13` with the 4 `CREATE INDEX IF NOT EXISTS` statements (Room's names); added to `ALL_MIGRATIONS`
- [x] 1.3 `Migration12To13Test` (androidDeviceTest): indexes exist and match the schema (`runMigrationsAndValidate`); `EXPLAIN QUERY PLAN` uses each new index; link rows unchanged; deleting a budget, a category and an account still cascades; other tables untouched
- [x] 1.4 Verify the golden test catches it: `./gradlew :core:database:testAndroidHostTest > build-log.txt 2>&1` fails in `MigrationSqlTest` (the 12→13 section is missing)
- [x] 1.5 Re-record: `./gradlew :core:database:testAndroidHostTest -PrecordMigrationSql=true >> build-log.txt 2>&1`; the diff of `migration-sql.golden.txt` is only the appended `=== 12 -> 13` section with 4 statements
- [x] 1.6 Verify: `./gradlew :core:database:allTests assembleDebug spotlessCheck >> build-log.txt 2>&1` is green, Room's KSP reports no foreign-key index warnings, and `schemas/…/13.json` is new while 1–12 are unchanged
- [x] 1.7 Verify: `./gradlew :core:database:connectedAndroidDeviceTest >> build-log.txt 2>&1`: all migration tests pass (46 + the new ones)

## 2. Non-null DAO lists (design D4)

- [x] 2.1 The 9 DAO functions return `List<…>` / `Flow<List<…>>` (no `?`)
- [x] 2.2 core:data: remove the now-unneeded `?.`, `.orEmpty()` and `?: emptyList()` on those results in `AccountRepositoryImpl`, `CategoryRepositoryImpl`, `BudgetRepositoryImpl`, `TransactionRepositoryImpl`; `DatabaseRoundTripTest` drops its `.orEmpty()`/`isNullOrEmpty()`
- [x] 2.3 Verify: `./gradlew :core:database:allTests :core:data:testDebugUnitTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green and the KSP output for core:database has no warnings

## 3. Docs

- [x] 3.1 CLAUDE.md: Room warnings are fixed, so a new warning is a finding; schema version 13
- [x] 3.2 Update `claude/kmp-migration-roadmap.md` (change 9; schema 13 on the branch, see design D5)

## 4. Final verification

- [x] 4.1 Full Android build: `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 4.2 Instrumented: `./gradlew :core:database:connectedAndroidDeviceTest >> build-log.txt 2>&1` passes
- [x] 4.3 iOS: `./gradlew :core:foundation:allTests :core:model:allTests :core:repository:allTests :core:domain:allTests :core:datastore:allTests :core:database:allTests :shared:allTests >> build-log.txt 2>&1` passes
- [x] 4.4 Smoke test on an Android device, installing over the change 8 build with at least two budgets (one limited to some categories and accounts): budgets, their categories and accounts are unchanged; editing and deleting a budget, a category and an account works; a backup made before the update restores
- [x] 4.5 `openspec validate add-budget-relation-indexes --strict` passes; then archive the change
