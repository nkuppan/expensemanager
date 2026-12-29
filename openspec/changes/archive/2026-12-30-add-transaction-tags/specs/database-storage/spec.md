# Delta: database-storage

## ADDED Requirements

### Requirement: Tag tables
Schema version 14 SHALL add `tag` and `transaction_tag`, with an index on each foreign-key column and
cascading deletes from both sides, and SHALL NOT change any existing row.

#### Scenario: Migration 13 to 14
- **WHEN** `Migration13To14Test` migrates a version-13 database with transactions to version 14 with `MIGRATION_13_14`
- **THEN** the schema matches `14.json`, the tag tables are empty and the other tables are unchanged
