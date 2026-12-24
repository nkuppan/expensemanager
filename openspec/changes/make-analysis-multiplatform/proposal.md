# Proposal: make-analysis-multiplatform

## Why
Dashboard and the iOS analysis tab need the analysis state and view model; the Vico charts stay Android-only for now.

## What changes
- KMP module: `AnalysisScreenViewModel`, state, `AnalysisInsightsUi`, the period-comparison mapper, Koin module and strings in `commonMain`.
- Screens, charts and previews (Vico, feature:category's chart items, core:common helpers) stay in `androidMain`.
- `PeriodComparisonUi.titleResId` becomes `CompareTitle`; the mapper uses kotlinx-datetime and an `expect formatDayMonth`; `chartLabel` uses `expect formatMonthAndYear`.
- No change to behaviour on Android.
