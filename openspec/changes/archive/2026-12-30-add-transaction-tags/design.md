# Design: add-transaction-tags

## Decisions

**D1. Two tables: `tag` and `transaction_tag`.** Renaming a tag is one row and filtering is by id.
Alternative: a comma-separated text column on `transaction`; rejected, a rename would rewrite every
transaction and names couldn't contain a comma. The pair is the link's primary key, so the same tag
can't be on a transaction twice. Both foreign keys cascade: deleting a tag keeps its transactions.

**D2. The filter is the shared one** (chosen by Naveen over a list-only filter like the amount
range), so a tag's totals show on Home and in Analysis. Budgets have their own query and ignore it,
as they ignore the other filters.

**D3. Any of the picked tags matches,** as picking several accounts or categories does.
Alternative: all of them; rejected as the default, it would behave unlike the filters beside it.

**D4. Matching runs in `GetTransactionWithFilterUseCase`, not in SQL.** Rows already carry their
tags, `TransactionRepository` keeps its queries, and there's no cost without a tag filter.
Alternative: a join in the two filtered queries; worth it only if tag filters over very long
histories turn out slow.

**D5. A deleted tag leaves the filter by itself.** `GetSelectedTagsUseCase` keeps only saved ids
that still exist. Otherwise every screen would be empty with no chip to remove.

**D6. The export column appears only when needed,** last, so existing files and spreadsheets built
on them don't change. In the PDF it takes 90 pt from the notes.

**D7. Name uniqueness is checked in Kotlin inside the DAO's transaction.** SQLite's NOCASE handles
ASCII only ("Ärzte" / "ärzte").

**D8. Debt rows hide while a tag filter is on,** as with the category and type filters: they have none.

## Risks

- A tag deleted while a form is open or an undo is pending → links are inserted by selecting from
  `tag`, so a missing one is skipped instead of failing the save.
- A backup from 1.4.43 restored in an older app → refused by the existing version check.

## Migration

`MIGRATION_13_14` creates the tables and their indexes. Golden SQL and `Migration13To14Test` added;
`latestVersion` in `MigrationFullChainTest` is 14. `schemas/…/14.json` is written by the first build
and must be committed.
