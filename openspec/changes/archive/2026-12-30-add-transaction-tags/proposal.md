# Proposal: add-transaction-tags

## Why

Asked 29 Dec: users want to add tags to a transaction and filter by them, to classify transactions
further than one category allows (a trip, a project, a person).

## What Changes

- **Tags** are the user's own labels, any number per transaction (income, expense or transfer).
  Names are unique ignoring case, up to 30 characters.
- **Form:** a Tags section with a chip per tag and "Add tag", which opens a sheet to pick tags or
  type a new one.
- **Filter:** a Tags section in the shared filter sheet and chips in the filter bar. It applies
  wherever the account and category filters do: Transactions, Home, Analysis, Categories, widget.
- **List rows** show "#Trip  #Office" under the notes. **Search** finds a tag by name.
- **Settings → Your data → Tags** (new module feature:tag): add, rename, delete, with the number of
  transactions of each tag.
- **CSV and PDF** get a last column, Tags, when an exported transaction has one.

Not in this change (decided 29 Dec): tags on recurring rules. Copies a rule logs have no tags, and
the form says so when a repeating entry has tags.

## Impact

- User-visible: **yes**, everything above, with "What's new" notes for 1.4.43 (16 languages, Play).
- Stored data: Room schema 13 → 14, two new tables, no existing row changes. New preference key
  `selected_tags` in `expense_manager_settings`.
- Exports without tags stay byte- and pixel-identical (the legacy equivalence tests are unchanged).
- Analytics: `tag_created` (`source`), `tag_renamed`, `tag_deleted`; `tag_count` on
  `transaction_created` and `filter_applied`. Never a tag's name.
- Modules: core:model, core:database, core:datastore, core:repository, core:data, core:domain,
  core:navigation, core:designsystem (`TransactionItem.tags`), feature:tag (new), feature:filter,
  feature:transaction, feature:settings, feature:budget, feature:category, feature:dashboard,
  feature:analysis, feature:export (label), appshell, app, shared.

## Rollback

Before a release: revert the commit. After one, the database is at version 14 and older code can't
open it, so ship a fix forward; the tag tables can stay unused.
