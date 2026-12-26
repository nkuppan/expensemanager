# Proposal: add-ios-photos

## Why
Parity plan step 5 (decided 25 Dec: add photos to iOS, reversing the 14 Dec "not in v1").
Category and account pictures and transaction attachments are hidden on iOS:
`rememberPlatformImagePicker()` is null and `IosImageStorageRepository` throws.

## What changes
- `rememberPlatformImagePicker()` iOS actual: gallery through `PHPickerViewController` (no
  photo-library permission needed) and camera through `UIImagePickerController` (camera
  permission, `NSCameraUsageDescription`).
- `IosImageStorageRepository`: saves a downscaled JPEG (same size and quality as Android) under
  Application Support in the backup format's folders (`category_images`, `account_images`,
  `transaction_attachments`), returns the absolute path (the shared rule: paths as `String`);
  deletes on remove.
- The shared screens show the photo options when the picker isn't null (no code change there).
- The attachment viewer opens iOS files (Coil 3 loads a path, already shared).
- Backup (add-ios-backup-and-restore) includes these folders.

## User-visible impact
iOS: pictures and attachments work. Android: none.

## Not in this change
PDF attachments on iOS; editing photos.

## Impact
core:designsystem (iOS picker actual), core:data (iOS image storage), iosApp (Info.plist camera
text), shared (Koin).

## Rollback
Revert; saved files stay and are ignored by older builds' iOS screens (hidden again).
