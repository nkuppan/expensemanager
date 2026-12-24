# Proposal: make-budget-multiplatform

## Why
With category, account, filter and transaction multiplatform, budgets can follow; dashboard needs them next.

## What changes
- KMP module: list and create screens, view models, gauge, state and strings in `commonMain`; previews in `androidMain`.
- The budget detail screen stays in `androidMain` because it shows feature:category's Vico spending chart.
- Date and percent text go through `expect/actual` (`rememberMonthYearFormatter`, `rememberMonthNameFormatter`, `toPercentLabel`); year and month numbers are plain kotlinx-datetime.
- Save/delete failures are a `BudgetCreateError` enum; `Uuid` replaces `UUID`.
- No change to behaviour on Android.
