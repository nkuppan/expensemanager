# Design: add-ios-backup-and-restore

## Decisions
### D1. Restore swaps in process
iOS apps can't restart themselves. Restore stops the Koin graph (cancels DataStore, closes the
database), moves the decoded database and files into place, starts the graph, and the shell
navigates to Home. *Alternatives:* ask the user to reopen the app — lost: confusing, and iOS may keep
the old process; Android's staged file read at next launch — lost: there's no next launch we control.

### D2. Files only
`UIDocumentPickerViewController` for both directions; no cloud SDK. *Alternatives:* iCloud Drive
container, Google Drive — deferred (25 Dec).

### D3. Same format, same files
Format 2 zip with the same folder names, so Android ↔ iOS restores work both ways; photos added by
add-ios-photos go in the same folders.

## Risks
- A failed swap leaves no database → copy to a temp file first, then atomic rename; keep the old
  file until the new one opens; tests restore a broken file and expect the old data back.
- A restore from a newer schema → reject when `userVersion` > `DATABASE_VERSION` (shared rule).
- Large backups and memory → stream the zip where `ZipCodec` allows; test with 200 attachments.

## Migration and rollback
No schema change. Revert removes iOS backups; files written stay readable by every version.
