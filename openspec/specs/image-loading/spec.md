# image-loading Specification

## Purpose

How the app's local photos (category and account pictures, transaction attachments) are loaded: Coil 3 from the file path, with no network dependency, so the same composables can run on Android and iOS.

## Requirements

### Requirement: Local photos load from their path
The app's local photos (category and account pictures, transaction attachments) SHALL be loaded
with Coil 3 from their absolute file path as a `String`, without a network dependency, so the
same composables can run on Android and iOS.

#### Scenario: A photo on disk
- **WHEN** `LocalImageLoadingTest` asks Coil 3 for a PNG written to a temporary folder (whose name contains a space), by its absolute path
- **THEN** the request succeeds with an image of the PNG's size

#### Scenario: A photo that was deleted
- **WHEN** `LocalImageLoadingTest` asks for a path where no file exists
- **THEN** the request returns an error result instead of throwing

#### Scenario: Photos on the phone
- **WHEN** the phone test opens a category and an account with a custom picture and a transaction with attachments
- **THEN** every picture shows, cropped to its tile as before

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
