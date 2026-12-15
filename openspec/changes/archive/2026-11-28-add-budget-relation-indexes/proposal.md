# Proposal: add-budget-relation-indexes

## Why

Room's compiler reports 13 warnings for core:database:

- **4: foreign-key columns without an index.** These are `budget_id` and `category_id` in
  `budget_category_relation`, and `budget_id` and `account_id` in `budget_account_relation`.
  Every delete or update of a budget, category or account makes SQLite scan these tables to
  enforce the `CASCADE` foreign keys. `BudgetDao.getBudgetCategories`/`getBudgetAccounts` scan
  them too, because they filter by `budget_id`, and they run once per budget each time the budget
  list is loaded.
- **9: DAO functions declared to return a nullable list** (`List<…>?` or `Flow<List<…>?>`). Room
  never returns null there: it returns an empty list. The `?` only makes callers handle a case
  that can't happen.

Decisions 27–28 Nov:
- the indexes get their own change, with schema 13 and migration 12→13;
- one plain index per column, as Room suggests and as migration 9→10 did;
- the nullable return types are cleaned up in the same change.

## What Changes

- **Schema 13.** Four indexes, named the way Room names them:
  - `index_budget_category_relation_budget_id`
  - `index_budget_category_relation_category_id`
  - `index_budget_account_relation_budget_id`
  - `index_budget_account_relation_account_id`

  They are declared with `indices = [...]` on `BudgetCategoryEntity` and `BudgetAccountEntity`.
  `DATABASE_VERSION` goes to 13, and Room exports `schemas/…/13.json`.
- **`MIGRATION_12_13`:** four `CREATE INDEX IF NOT EXISTS` statements, the same form as 9→10.
  No table is rebuilt and no row changes, so the migration can't fail on existing data.
- **Tests:**
  - `Migration12To13Test` (device): the indexes exist and match the schema; budget queries and
    cascades use them (`EXPLAIN QUERY PLAN`); existing link rows are unchanged; cascading deletes
    still work; the other tables are untouched.
  - The golden SQL file is re-recorded deliberately. It gains a `12 -> 13` section with the 4
    statements, and sections 1→2 to 11→12 stay byte-identical.
- **DAO return types:** the 9 functions return non-null lists. In core:data, the safe calls and
  `?: emptyList()` on their results are removed. The `core:repository` interfaces are unchanged.
- **Docs:** CLAUDE.md, where the KSP warnings note goes away; the roadmap.

**User-visible impact:** none that users notice. Deleting accounts, categories or budgets and
loading the budget list get faster with many budgets. As with every schema bump, a backup made by
this version can't be restored by an older app version: it's rejected with the existing "made by
a newer version" message. Older backups restore and are migrated as before. No "What's new" notes,
because nothing visible changes.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `database-storage`:
  - schema 13 with indexed foreign keys;
  - Room's compiler reports no warnings;
  - DAO list queries never return null.

## Impact

- **core/database:**
  - `BudgetCategoryEntity`, `BudgetAccountEntity`, `ExpenseManagerDatabase` (version);
  - `DatabaseMigrations.kt` (`MIGRATION_12_13`, `ALL_MIGRATIONS`);
  - 4 DAOs (`AccountDao`, `CategoryDao`, `BudgetDao`, `TransactionDao`);
  - `schemas/…/13.json` (new);
  - `src/commonTest/resources/migration-sql.golden.txt`;
  - `src/androidDeviceTest/…/Migration12To13Test.kt` (new);
  - the iOS round-trip test, which uses `.orEmpty()` today.
- **core/data:** `AccountRepositoryImpl`, `CategoryRepositoryImpl`, `BudgetRepositoryImpl`,
  `TransactionRepositoryImpl`.
- **Docs:** CLAUDE.md and the roadmap.
- **Not in scope:**
  - nullable list types in the `core:repository` interfaces and use cases (a wider API change);
  - unique constraints on the link tables (decision 28 Nov).

**Rollback:** revert the change's commits on `feature/kmp-migration`. A device that already ran
migration 12→13 holds a version-13 file that a reverted (version 12) build can't open, and a debug
install would need its data cleared. No release ships from this branch before it merges, so
reverting only affects development devices.
