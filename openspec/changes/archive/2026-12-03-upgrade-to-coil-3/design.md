# Design: upgrade-to-coil-3

## Context

- Coil 2.7.0 (`coil-compose`) is used only by core:designsystem, in three composables that all call
  `AsyncImage(model = File(path), contentScale = ContentScale.Crop)`. No custom `ImageLoader`, no
  network images, no R8 rules for Coil.
- Photos are saved by `ImageStorageRepositoryImpl` (core:data androidMain) as
  `files/<category_images|account_images|transaction_attachments>/<UUID>.jpg`; the path is stored
  as a `String`. A file is never rewritten in place: a new picture gets a new UUID name.
- Phase 3 will move these composables to commonMain, where `java.io.File` and Coil 2 aren't
  available.

## Goals / Non-Goals

**Goals:** Coil 3 on Android with identical behaviour; the composables' image model already in the
shape commonMain needs.

**Non-Goals:** Compose Multiplatform or composeResources; iOS image loading; network images; a
custom `ImageLoader`.

## Decisions

### D1. Coil 3.6.3, `coil-compose` only
The latest stable Coil 3. `coil-compose` brings `coil` and `coil-compose-core`; no
`coil-network-*` artifact, since every image is a local file (Coil 3 no longer loads from the
network without one, which matches what the app needs).

*Alternatives:* staying on Coil 2 until Phase 3 (mixes a library upgrade into the multiplatform
move, decided against 3 Dec); Kamel or Landscapist (another library for no gain; Coil is already
in use).

### D2. Absolute path `String` as the model
`AsyncImage(model = path, …)`. Coil 3 reads a string without a scheme as a file path
(`FileUriFetcher`), on Android and iOS alike.

*Alternatives:* keep `File(path)` (Android/JVM only; Phase 3 would have to change it again);
`okio.Path` (works, but adds Okio to the call sites for no benefit over the plain string the rest
of the app already passes around).

### D3. Default `ImageLoader`, no last-modified cache key
Coil 3 drops a file's last-modified time from its cache key by default. The app never rewrites a
photo at the same path (new UUID per picture), so the key changes nothing; no
`addLastModifiedToFileCacheKey`. Coil 3's default 4096 × 4096 output cap is far above the 64 dp
and 40 dp tiles the photos are drawn in.

*Alternative:* a configured `SingletonImageLoader.Factory` in `:app` restoring the Coil 2 key
(more code for a case that can't happen).

## Risks / Trade-offs

- **A path with spaces or `%` is misread as a URI** → the files are always
  `<app files dir>/<folder>/<UUID>.jpg`; `LocalImageLoadingTest` loads one from a temp folder whose
  name contains a space.
- **A restored backup puts different pictures under existing names** → names are UUIDs, so a
  restored picture under the same name is the same picture; the restore restarts the app, which
  clears the memory cache anyway.
- **Coil 3 needs a newer Compose than the app has** → the debug and release builds in the
  verification group catch it.

## Migration Plan

1. Version catalog and the three composables; `LocalImageLoadingTest`.
2. CLAUDE.md.
3. Final verification with a phone test of every place a photo shows.

**Rollback:** revert the commits; nothing stored changes.
