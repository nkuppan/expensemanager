# Proposal: make-export-multiplatform

## Why
feature:export was the last consumer blocking on the account and filter conversions; with both multiplatform it can follow, so the export flow's state and layout are shared.

## What changes
- KMP module: layout, state, view model, strings in `commonMain`; the Android file picker and sharing in `androidMain`.
- `ExportState` / `ExportEvent` drop `UiText` and Android `Uri`; the screen resolves strings.
- feature:filter's `dateRangeDescription` becomes public.
- No change to exported files, analytics or behaviour on Android.
