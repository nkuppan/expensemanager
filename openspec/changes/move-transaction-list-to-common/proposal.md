# Proposal: move-transaction-list-to-common

## Why
Parity plan step 1 (roadmap, 21 Dec): the transaction list (Home's Transactions tab and its own
route) is Android code, so iOS shows "not available yet".

## What changes
- feature:transaction: the list's screen, view model, state, actions and events move to
  `commonMain`; previews stay in `androidMain`. Its Koin entry moves to a shared
  `TransactionListViewModelModule` (Android's `TransactionViewModelModule` includes it).
- `CategoryDisplayNames` (interface) is shared; `LocalizedCategoryDisplayNames` stays Android; iOS
  binds `CategoryDisplayNames.Stored` (search matches stored names until iOS reads the app language).
- Day header: core:common's `fromCompleteDate().toDate()/toMonthYear()/toDay()` become a shared
  day-key parse and `formatListMonthYear`/`formatListWeekday` (expect/actual; Android keeps
  `SimpleDateFormat("MMMM yyyy"/"EEEE")` in the default locale); `toCompleteDateWithDate()` becomes
  core:foundation's `toLocalDateIn().toDayKey()` (same `dd/MM/yyyy` key).
- `BackHandler` from core:designsystem; feature:filter moves to `commonMain` dependencies.
- App shell: `TransactionList` moves from `PLATFORM_ROUTES` to `SHARED_ROUTES`; iOS shows the list
  in Home's Transactions tab.
- No change on Android.
