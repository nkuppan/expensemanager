# Proposal: make-debt-multiplatform

## Why
The lent/borrowed ledger already has shared use cases and models; sharing its screens and view models finishes the feature for iOS.

## What changes
- KMP module: list, person and entry screens, view models, Koin module and strings in `commonMain`.
- Android-only edges behind `expect/actual`: `rememberContactPicker` (system contact picker; null on iOS, the button is hidden) and `rememberShareText` (reminder share sheet).
- `DebtEntryEvent.ShowMessage` carries a `DebtMessage` enum; `labelRes()`/`accountLabelRes()` return `StringResource`; dates use core:settings' display helpers.
- No change to behaviour on Android.
