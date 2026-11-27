## ADDED Requirements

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
