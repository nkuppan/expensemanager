# Design: add-budget-relation-indexes

## Context

- **The two link tables** (`budget_category_relation`, `budget_account_relation`) each have a text
  primary key `id` and two `CASCADE` foreign keys, and no index besides the primary key.
- **`BudgetRepositoryImpl.getBudgets()`** maps every budget through
  `budgetDao.getBudgetAccounts(id)` and `getBudgetCategories(id)`. Those queries filter by
  `budget_id`.
- **Cascades:** deleting a budget, account or category makes SQLite look up child rows in these
  tables by the foreign-key column, which is a full scan without an index.
- **Migration 9→10** is the precedent: index-only, with `CREATE INDEX IF NOT EXISTS` and Room's
  default index names, and `Migration9To10Test` checks the indexes, the query plans, rows and
  cascades.
- **The 9 nullable list returns** are in `AccountDao` (1), `CategoryDao` (2), `BudgetDao` (3) and
  `TransactionDao` (3). Callers are only in core:data's repository implementations (plus the iOS
  round-trip test).

## Goals / Non-Goals

**Goals:**
- Index every foreign-key column, so Room's compiler reports no warnings.
- An index-only migration that can't fail and leaves every row unchanged.
- DAO list return types that say what Room does.

**Non-Goals:**
- Uniqueness of budget–category or budget–account links.
- Nullable types in `core:repository`, use cases or the UI.
- Any other schema change.

## Decisions

### D1. One plain index per foreign-key column
The indexes are `Index(value = ["budget_id"])` and `Index(value = ["category_id"])` (and
`account_id`), so Room names them `index_<table>_<column>`. The migration's SQL is exactly Room's
`createSql` from `13.json`, so `runMigrationsAndValidate` accepts it.

*Alternatives:*
- Composite `UNIQUE(budget_id, category_id)` plus a single index on the second column: it would
  also prevent duplicate links, but the migration fails if a user already has duplicates, so it
  would need a dedupe step that deletes user rows. Rejected 28 Nov.
- A composite non-unique index on (`budget_id`, `category_id`): it would serve `budget_id` lookups
  but not cascades from categories. Room would still warn for the second column. Rejected.

### D2. Migration 12→13 is index-only
- The migration runs four `CREATE INDEX IF NOT EXISTS` statements: no table rebuild, no data
  copy, no `PRAGMA foreign_keys` change.
- `IF NOT EXISTS` makes a partly applied migration safe to run again. Room runs migrations in a
  transaction anyway.
- Building an index on a few hundred link rows takes milliseconds, so first launch after the
  update isn't noticeably slower.

### D3. The golden SQL file is re-recorded on purpose
`MigrationSqlTest` must fail until the golden file is updated, which proves it covers the new
migration.
- Group 1 runs it after adding the migration to confirm it fails on the new section.
- Then group 1 re-records with `./gradlew :core:database:testAndroidHostTest -PrecordMigrationSql=true`.
- The reviewed diff must be only the appended `=== 12 -> 13` section with the 4 statements.

### D4. Non-null DAO lists; repository interfaces unchanged
- The DAO declarations lose their `?`.
- In core:data, `?.map`, `.orEmpty()` and `?: emptyList()` on those results are removed where
  they only handled the impossible null, so Kotlin doesn't report them as unnecessary.
- The repository interfaces in `core:repository` keep `Flow<List<X>?>`. Changing them touches
  use cases, view models and their tests across many modules, which is a separate cleanup.

*Alternative:* do both now. Rejected: it doubles the change and mixes a database change with an
API cleanup.

### D5. Coordinating the schema number with `main`
`main` keeps shipping the Android app while this branch is open.
- If `main` adds its own migration 12→13 before this branch merges, the two schemas collide.
- The later one to merge renumbers to 13→14 and re-records the golden file.
- This change records version 13 in the roadmap, so anyone planning a schema change on `main`
  sees it.

## Risks / Trade-offs

- **The migration's SQL differs from Room's expected index** (for example, a wrong name) →
  `runMigrationsAndValidate(13, …)` fails in the device test. The statements are copied from
  `13.json`'s `createSql`.
- **A schema change on `main` meanwhile** → D5: renumber at merge time; the roadmap carries the
  number.
- **Rollback on development devices can't reopen a version-13 file** → reinstall or clear data
  (stated in the proposal). Users aren't affected, because nothing ships from this branch.
- **A caller relied on null** → none does: Room never returned null, and the repository
  implementations already map null to empty.

## Migration Plan

1. Group 1: indexes, version 13, migration, golden file re-recorded, device test.
2. Group 2: non-null DAO lists and the core:data callers.
3. Docs, then the final verification: full Android build, device tests, iOS tests, and installing
   over the change 8 build on a phone with budgets.

**Rollback:** revert the commits. Development devices that ran 12→13 need their app data cleared.

## Found while applying

- `MigrationFullChainTest` pins the newest version (`latestVersion`) on purpose; it had to move to
  13 with the migration. CLAUDE.md's schema checklist now says so.
- D3 worked as intended: `MigrationSqlTest` failed on the missing `12 -> 13` section, and the
  re-recorded golden diff was only that section.
- After both groups, Room's compiler reports no warnings for any target.
