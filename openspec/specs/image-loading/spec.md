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
