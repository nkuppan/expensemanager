# Proposal: move-recurring-and-budget-details-to-common

## Why
Parity plan step 1 (roadmap, 21 Dec): the last screens of the step still in Android code.

## What changes
- feature:transaction: recurring list and edit (screens, view models, state, actions, events) to
  `commonMain`; `BackHandler` from core:designsystem; date/time display from core:settings (same
  functions core:common forwards to). Their Koin entries move to a shared
  `RecurringTransactionsViewModelModule` (Android includes it; iOS registers it).
- feature:budget: `BudgetDetailScreen` to `commonMain` (its chart and list are shared now).
- App shell: `RecurringTransactions`, `RecurringTransactionEdit`, `BudgetDetails` move to
  `SHARED_ROUTES`. `PLATFORM_ROUTES` is down to onboarding, the transaction form wrapper, export,
  reminder, auto backup and restore.
- No change on Android.
