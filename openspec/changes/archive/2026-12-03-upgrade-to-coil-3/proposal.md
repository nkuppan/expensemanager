# Proposal: upgrade-to-coil-3

## Why

Phase 3 moves core:designsystem to Compose Multiplatform. Its photos (category and account
pictures, transaction attachments) load with Coil 2, which is Android-only; Coil 3 runs on Android
and iOS. Decided 3 Dec: upgrade Coil on its own, Android-only, before the first Phase 3 change, so
any difference in image loading shows up separately from the move to shared code.

## What Changes

- **Coil 2.7.0 → Coil 3.6.3** (`io.coil-kt:coil-compose` → `io.coil-kt.coil3:coil-compose`,
  package `coil` → `coil3`). No network artifact: the app only shows local files.
- **Photos are requested by their absolute path as a `String`** instead of `java.io.File`, in the
  three places that show them (`IconOrCustomImage`, `AttachmentThumbnail`,
  `IconAndColorComponent`). This is the plain-value form shared code needs (CLAUDE.md: a file
  crosses boundaries as its absolute path), so Phase 3 can move these composables unchanged.
- **Test:** `LocalImageLoadingTest` (core:designsystem, Robolectric) loads a PNG by its path
  through Coil 3 and checks a missing file fails without crashing.

**User-visible impact:** none. The same photos show in the same places, cropped the same way.

## Capabilities

### New Capabilities
- `image-loading`: how the app's local photos are loaded and what a missing file does.

### Modified Capabilities
None.

## Impact

- **gradle/libs.versions.toml:** the Coil version and coordinates.
- **core:designsystem:** the three composables above; a new test.
- **Docs:** CLAUDE.md (images in core:designsystem load with Coil 3 from a path string).
- **Not in scope:** Compose Multiplatform, composeResources and moving any component to
  commonMain (the next two changes); network images (the app has none).

**Rollback:** revert this change's commits on main. Nothing stored changes (photos keep their
files and paths), so a release with this change can be rolled back without data loss.
