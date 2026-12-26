# Design: add-ios-auto-backup

## Decisions
### D1. Background task plus on open
iOS runs `BGProcessingTask`s when it chooses (often overnight on power); the on-open check makes
sure an overdue backup happens anyway. *Alternatives:* on open only — lost (decided 25 Dec);
`BGAppRefreshTask` — lost: 30 s budget, too short for large backups.

### D2. Fixed folder in Documents
`Documents/Backups`, visible in Files. *Alternative:* a user-picked folder (security-scoped
bookmark) — lost for v1: bookmarks go stale, more failure states; can come later.

### D3. Device-local settings
Auto backup settings stay in `expense_manager_device_local` (not restored with a backup), as on
Android.

### D4. As built (25 Dec)
`AutoBackupFiles` moved to commonMain (kotlinx-datetime, same names; `AutoBackupFilesTest`
unchanged). The task is registered from Kotlin in `SharedApp.start()`, which Swift calls in the
app's `init` (before launch finishes, as `BGTaskScheduler` requires). iOS gets a Drive-less
`CloudBackupRepository` and an `AutoBackupScheduler` that submits the background request; the
Backup page hides the folder card and Drive on iOS.

## Risks
- Documents is included in the iCloud device backup → that's wanted (the backups survive a phone
  restore); the device-local store stays excluded.
- A backup during a save → the snapshot uses `useWriterConnection`, as Android.
- BG task never runs → the on-open path; a test covers "overdue at launch".

## Migration and rollback
No schema change; revert leaves the files in place.
