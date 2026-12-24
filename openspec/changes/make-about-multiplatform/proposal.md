# Proposal: make-about-multiplatform

## Why

Phase 3, change 26. feature:about (About, and the open source licences list and detail) is the next
small Android-only feature (840 lines). What held it on Android: `R.string`/`R.drawable`, `Locale.ROOT`,
`String(bytes, offset, length, Charsets.UTF_8)`, `core:common`'s `getAppVersionName()` (the view
model already had the version from `DevicePropertyRepository`), `koinViewModel` from `koin-android`,
and the licences reader that opens Android raw resources.

## What Changes

- **feature:about becomes Kotlin Multiplatform** (`commonMain`: screens, view models, the licences
  parser and repository interface; `androidMain`: previews, `RawResourceLicensesRepository`, Android's
  `AboutViewModelModule`).
- **Strings and the four icons** (github, twitter, instagram, mail) move to `composeResources`
  (16 languages; vector tint attribute and `@android:color/black` replaced by literal colours).
- **Plain replacements:** `lowercase()` for `lowercase(Locale.ROOT)`, `decodeToString` for the UTF-8
  `String(...)`; the version shown comes from the view model's state (`DevicePropertyRepository`).
- **Koin:** `AboutSharedViewModelModule` (common, the three view models) is included by Android's
  `AboutViewModelModule`, which adds the Android licences repository. iOS adds its own repository
  with the real iOS app (Phase 4); not in the iOS graph yet.
- **Settings** reads the About title through `aboutUsTitle()`.
- **Tests:** `OpenSourceLicenseParserTest` moves to `androidHostTest` unchanged.

## Impact

User-visible: none. Modules: feature:about, feature:settings (one string), CLAUDE.md.
Stored data: untouched.

## Rollback

Revert this change's commits on `main`.

## Out of scope

An iOS licences source; the Terms/Privacy links (already behind `ShareRepository`).
