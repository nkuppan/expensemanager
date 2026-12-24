# Proposal: move-category-transactions-to-common

## Why
Parity plan step 1 (roadmap, 21 Dec): Home's Categories tab (category spending with the donut) is
Android code, so iOS shows "not available yet".

## What changes
- core:designsystem: `PieChartView` (Vico donut) moves to `commonMain`. Same library, Vico 3.3.1:
  its `compose` artifact is Compose Multiplatform since Vico 3, so no version change.
- feature:category: the `transaction` package (spending tab screen, items, donut card, view model,
  actions) moves to `commonMain`; previews stay Android. `UiState` (was core:common, used only
  here) becomes the package's own; `toColorInt`/`toColor()` become core:foundation's
  `parseColorInt`; the percentage label is `toPercentLabel()` (expect/actual; Android keeps
  core:common's `toPercentString`). The view model joins `CategorySharedViewModelModule`.
- App shell: `CategoryTransaction` moves to `SHARED_ROUTES`; iOS shows it in Home's Categories tab.
- No change on Android.
