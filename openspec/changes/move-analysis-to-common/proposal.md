# Proposal: move-analysis-to-common

## Why
Parity plan step 1 (roadmap, 21 Dec): Analysis, the last of Home's tabs, is Android code.

## What changes
- feature:analysis: the screens (charts, insights, period comparison) move to `commonMain`, with
  Vico 3.3.1 (`compose`, `compose-m3`, both Compose Multiplatform) as common dependencies.
- The view model no longer reads the theme: the chart was rebuilt on a theme change through
  `key(isDarkTheme)`; `isDarkTheme` now comes from the current colours (background luminance), so
  the rebuild is the same and Analysis no longer needs the theme repository (missing on iOS).
- Seams (`AnalysisPlatformText.kt`): `formatCompactNumber` (Android: core:common's
  `getCompactNumber`), weekday names (`fullName`/`shortName`; Android: java.time as before).
- core:designsystem: `getIncomeColor`/`getExpenseColor` move to `commonMain` (unchanged).
- Period label: feature:filter's `dateRangeNameWithDates`.
- App shell: `AnalysisScreen` moves to `SHARED_ROUTES`; iOS shows it in Home's Analysis tab.
- No change on Android.
