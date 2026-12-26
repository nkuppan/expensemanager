# Proposal: add-ios-auto-backup

## Why
Parity plan step 4 (decided 25 Dec: background task plus on open). `IosAutoBackupRepository` is a
placeholder (off, `SKIPPED`), and `AutoBackupViewModel` doesn't resolve on iOS.

## What changes
- `IosAutoBackupRepository` (core:data iosMain) on the shared settings (`AutoBackupSettings`,
  device-local store as on Android): writes to the app's `Documents/Backups` folder, which the Files
  app shows under "On My iPhone → Expense Manager" (`UIFileSharingEnabled`,
  `LSSupportsOpeningDocumentsInPlace`); keeps the last 7 (`KEEP_LAST_BACKUPS`); `prepareShare`
  through the share sheet.
- When it runs: a `BGProcessingTaskRequest` (identifier `com.naveenapps.expensemanager.autobackup`,
  registered at launch from Swift, which calls `SharedApp.runAutoBackupIfDue()`) and, as the
  reliable path, at launch and on return to the foreground when the backup is overdue.
- Failure warning: the shared failure rules; the notification through the iOS scheduler.
- The Auto backup screen moves to feature:settings commonMain; "Choose folder" is Android-only
  (iOS shows the fixed Files location).
- `AutoBackupScreen` joins `SHARED_ROUTES`.

## User-visible impact
iOS: automatic daily/weekly backups visible in Files. Android: none.

## Not in this change
A user-chosen folder on iOS (security-scoped bookmark), cloud.

## Impact
core:data (iOS auto backup), core:notification (failure notification on iOS), feature:settings
(screen), shared (`runAutoBackupIfDue`), iosApp (BG task registration, Info.plist keys), appshell.

## Rollback
Revert; backups already written stay in Files and restore normally.
