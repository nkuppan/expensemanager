# Proposal: add-ios-backup-and-restore

## Why
Parity plan step 4 (decided 25 Dec: Files only in v1, no cloud). The backup format is shared and
Android-made backups decode on iOS (change 12), but iOS has no `BackupRepository`, and the Backup
and Restore screens are Android code (`RestoreViewModel` doesn't resolve on iOS).

## What changes
- `IosBackupRepository` (core:data iosMain): snapshot the database through `useWriterConnection`
  (as Android's `snapshotDatabase`), zip it with the app's files (`category_images`,
  `account_images`, `transaction_attachments`) in format 2, encrypt with the built-in key or the
  user's passphrase (`BackupFormat`), and write it where the user picked (document picker).
  `protectBackup` the same way.
- Restore on iOS: decode, validate (`userVersion`, zip-slip rule), then swap in process: stop the
  graph (`SharedApp.stop()`), replace the database and files, start it again and return to Home.
  Android keeps `PendingDatabaseRestore` and its restart.
- The Restore screen and the shared backup components move to feature:settings commonMain; the
  file picker and the restart are `expect` seams (Android: SAF and the cold restart, unchanged;
  iOS: `UIDocumentPickerViewController` (a copy of the picked file) and `AppRestarter`, which runs
  `SharedApp.restart()`). Making a backup from the UI is the Auto backup screen's "Back up now"
  (change add-ios-auto-backup; Android has no separate manual-backup screen either).
- `RestoreScreen` joins `SHARED_ROUTES`.

## User-visible impact
iOS: back up to Files and restore from Files (Android backups too). Android: none.

## Not in this change
Automatic backup (add-ios-auto-backup); iCloud/Drive on iOS (later, decided 25 Dec).

## Impact
core:data (iOS backup repository, restore swap), shared (`SharedApp` restart hook), feature:settings
(screens to commonMain, picker seams), appshell (route), core:database (none: same file name).

## Rollback
Revert; a backup written by this build uses the existing format, so older builds restore it.
