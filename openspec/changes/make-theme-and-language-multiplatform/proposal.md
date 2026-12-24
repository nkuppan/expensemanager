# Proposal: make-theme-and-language-multiplatform

## Why

Phase 3, change 25. `feature:theme` (163 lines) and `feature:language` (133 lines) are the next
smallest Android-only features, but unlike country and currency they are not blocked by the
features themselves: they are blocked by two **models in core:model that carry Android values**.

- `Theme(mode: Int, titleResId: Int)`: `mode` is an `AppCompatDelegate.MODE_NIGHT_*` constant
  (-1 follow system, 1 light, 2 dark, 3 battery saver), stored as that Int in the DataStore file
  `expense_manager_settings`; `titleResId` is an Android `R.string` id from core:data.
- `AppLocale(tag: String, titleResId: Int)`: `titleResId` is an Android `R.string` id.

A shared view model cannot create `Theme(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, R.string…)`
(both ViewModels do, as initial state), and `ThemeViewModel` maps `MODE_NIGHT_*` to analytics
names. So the models change first; the two features then move like country and currency.

Surveyed 19 Dec: `Theme` / `AppLocale` / `titleResId` appear in core:model, core:domain (8 use
cases), core:data (`ThemeRepositoryImpl`, `LocaleRepositoryImpl`, `ThemeRepositoryImplTest`),
`:app` (`MainViewModel`, `MainActivity`, `UserPropertiesTracker`, `MainViewModelTest`),
feature:settings (`SettingsScreen`), feature:theme and feature:language. `MODE_NIGHT_*` is used in
27 other places (analytics buckets, the demo seeder, the Compose theme helper).

## What Changes

- **core:model:** `ThemeMode` enum (`SYSTEM`, `LIGHT`, `DARK`, `BATTERY_SAVER`) with `storedValue: Int`
  equal to today's `AppCompatDelegate` constants (-1, 1, 2, 3) and `fromStored(Int)`; `Theme(mode: ThemeMode)`.
  `AppLocale(tag: String)` (the title is the language's own name, or "system default" for the empty tag).
  No `titleResId` in core:model any more. A `ThemeModeTest` pins the stored values to the constants.
- **Titles in the UI:** each feature maps `ThemeMode` / `AppLocale.tag` to its string
  (`Res.string.light` …, `language_english` …) in its own `composeResources`; feature:settings and the
  theme/language dialogs read them through one shared function each.
- **core:data (Android):** repositories build the new models; `ThemeRepositoryImpl` converts
  `ThemeMode` to `AppCompatDelegate.MODE_NIGHT_*` only where it calls `setDefaultNightMode`.
  The DataStore still holds the same Int (never rename or retype: stored settings must keep reading).
- **feature:theme and feature:language become Kotlin Multiplatform**, like country and currency
  (`commonMain`, strings in `composeResources`, previews in `androidMain`, `lintDebug` hook).
  `AppCompatDelegate` is gone from both.
- **iOS:** `ThemeRepository` and `LocaleRepository` have no iOS implementation yet, so these view
  models resolve there only after Phase 4 adds them (`IosKoinGraphTest` lists them as pending).

## Impact

- User-visible: **none** (same options, labels and behaviour; no "What's new").
- Modules: core:model, core:domain (signatures), core:data, `:app`, feature:settings, feature:theme,
  feature:language, `analytics` buckets, CLAUDE.md.
- Stored data: untouched; `ThemeModeTest` and the existing `ThemeRepositoryImplTest` guard the mapping.

## Rollback

Revert this change's commits on `main`. Nothing is stored or migrated.

## Out of scope

iOS theme and locale repositories (Phase 4); the Compose theme helper `shouldUseDarkTheme`; the
language list's order or names.
