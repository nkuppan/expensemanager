# Proposal: make-filter-multiplatform

## Why
feature:filter (date range, transaction type, account and category filters) is used by transactions, analysis, category, dashboard, settings and export. Export and account can't become multiplatform while it is an Android library.

## What changes
- feature:filter becomes a KMP module; screens, view models and strings in `commonMain`, previews in `androidMain`.
- Period names come from the module's own composeResources; the period's date text stays platform code behind `dateRangeDescription` (Android: core:common `DateRangeText`, unchanged output).
- No change to stored filter settings, analytics or behaviour.
