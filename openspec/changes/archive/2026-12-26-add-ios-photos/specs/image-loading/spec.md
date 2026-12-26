## ADDED Requirements

### Requirement: Photos on iOS
On iOS the user SHALL be able to add category and account pictures and transaction attachments
from the photo library or camera; they SHALL be stored as JPEG in the backup format's folders and
referenced by absolute path.

#### Scenario: Saved where backups look
- **WHEN** the iOS storage test saves a category image
- **THEN** the file is under `category_images/` in Application Support and the returned path loads

#### Scenario: Picker offered on iOS
- **WHEN** `rememberPlatformImagePicker()` is called on iOS
- **THEN** it is not null and offers the gallery (and the camera when available)
