# Design: add-ios-photos

## Decisions
### D1. PHPicker for the gallery
No photo-library permission prompt; the user picks only what's shared. *Alternative:*
`UIImagePickerController` for both — lost: needs full library access on older flows.

### D2. Same folders as the backup format
Files go where `BackupFormat` expects them, so backups carry them and Android ↔ iOS restores
keep pictures. *Alternative:* Documents — lost: visible in Files and mixed with backups.

### D3. Same downscale
Long edge and JPEG quality equal Android's constants, moved to a shared constant.

## Risks
- HEIC from the picker → load as `UIImage` and re-encode as JPEG.
- Camera on the simulator is missing → the camera option is hidden when
  `UIImagePickerController.isSourceTypeAvailable(.camera)` is false.

## Migration and rollback
No schema change; revert hides the options again.
