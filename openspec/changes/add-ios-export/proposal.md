# Proposal: add-ios-export

## Why
Parity plan step 4. The CSV/PDF report and the PDF layout are shared (change 13, `IosPdfRenderer`
exists), but the Export screen is Android code (a platform route) and `ExportFileUseCase` has no
iOS repository (`USE_CASES_NOT_ON_IOS_YET`).

## What changes
- `ExportScreen` and its components move to feature:export commonMain; the destination picker
  becomes an `expect` seam (Android: the SAF "create document" launcher, unchanged; iOS: no
  picker, the share sheet with "Save to Files").
- `IosExportRepository` (core:data iosMain): builds the report with an iOS `ExportText` (Compose
  resources and core:settings' display text), writes CSV/PDF to the app's caches, then saves or
  shares it (`ShareRepository.share`, from add-ios-share-and-links).
- `ExportScreen` joins `SHARED_ROUTES`; `IosShell`'s placeholder is removed.

## User-visible impact
iOS: Export works (save to Files or share). Android: none (same screen, same files; the CSV and
PDF legacy-equivalence tests stay green).

## Not in this change
Scheduled exports; printing beyond the share sheet's Print.

## Impact
feature:export (commonMain screen, expect picker), core:data (iOS export repository and
`ExportText`), appshell (route), shared (Koin, `IosKoinGraphTest` must-resolve list).

## Rollback
Revert; no stored data.
