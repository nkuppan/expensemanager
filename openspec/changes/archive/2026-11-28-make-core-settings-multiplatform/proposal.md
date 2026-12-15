# Proposal: make-core-settings-multiplatform

## Why

`core:settings` formats and parses every amount the app shows or reads from a text field. It's
used by core:data, app and five feature modules (`NumberFormatRepository`,
`NumberFormatSettingRepository`, `NumberFormatType`). It's still an Android-only module built
on `java.text.NumberFormat`, so iOS can't show or enter an amount.

While reading it for this change, I found a bug. `NumberFormatRepositoryImpl` captures
`Locale.getDefault()` once, when Koin first creates the app-wide instance. After an in-app
language switch (`AppCompatDelegate.setApplicationLocales`), amounts keep the previous
language's decimal and grouping separators until the app restarts, for example "1,234.5" after
switching to German.

Decisions 29 Nov:
- iOS gets its own formatter now (NSNumberFormatter), checked by one shared contract test;
- the code stays in `core:settings`, converted in place;
- the locale bug is fixed in this change.

## What Changes

- **`core:settings` becomes Kotlin Multiplatform** (`naveenapps.plugin.kmp.library`). Package
  names stay the same, so the seven modules that use it don't change their imports.
  - `commonMain` holds `NumberFormatType` (with `toEnumValue`), both repository interfaces,
    `NumberFormatSettingRepositoryImpl`, and `NumberFormatSettingsDatastore` (same file
    `expense_manager_settings`, same key `number_format_type`, same int values).
  - `commonMain` also holds `NumberFormatRepositoryImpl` with the shared rules: which format each
    setting uses, two decimals at most, and the parse order (localized editing format, then a
    plain `.` decimal, then the grouped format, always reading the whole string).
  - The locale-specific symbols come from a small platform interface, `LocaleNumberFormats`.
  - `androidMain` holds the Koin module (with its duplicated `NumberFormatSettingRepository`
    registration removed) and `java.text` formats for the current locale.
  - `iosMain` holds `NSNumberFormatter` formats for the current locale, and
    `createNumberFormatRepository()`, which opens the same settings file under Application
    Support/datastore/ through core:datastore's `createDataStore`.
- **The formatter follows the current locale.** It resolves the locale on every call instead of
  once at creation, and caches the formats per locale. On Android it uses the app's locale from
  `AppCompatDelegate.getApplicationLocales()`, falling back to `Locale.getDefault()`; on iOS,
  `NSLocale.currentLocale`.
- **Tests:**
  - `NumberFormatContractTest` (`commonTest`) runs on the JVM and the iOS simulator. It covers
    round trips for all locales and both settings, the editing format without scientific
    notation, accepting a `.` decimal in comma-decimal locales, grouped input, rejecting partial
    input, two decimals for display, and that a locale change takes effect on the next call.
  - It replaces core:data's `NumberFormatRepositoryImplTest`.
  - The settings store gets a round-trip test on both platforms.
- **Release notes:** a "What's new" line for 1.4.34 in all 16 languages and the 17 Play
  release-notes files: amounts use the right separators straight after changing the app
  language.
- **CI and docs:** `shared-ios` adds `:core:settings:allTests`; CLAUDE.md and the roadmap are
  updated.

**User-visible impact:** one bug fix. After changing the app language, amounts immediately use the
new language's separators instead of only after a restart. Everything else formats exactly as
before, and the stored setting is unchanged.

## Capabilities

### New Capabilities
- `number-formatting`: how amounts are formatted and parsed on each platform, and the locale
  they follow.

### Modified Capabilities
- `shared-code-boundaries`: core:settings joins the shared modules.
- `kmp-build`: CI's `shared-ios` job includes core:settings.

## Impact

- **core/settings:** the build file; sources move to `src/commonMain`, `src/androidMain` and
  `src/iosMain`; new `src/commonTest`, `src/androidHostTest` and `src/iosTest`.
- **core/data:** `NumberFormatRepositoryImplTest` moves into core:settings as the contract test.
  `CurrencyRepositoryImplTest` and feature tests keep building `NumberFormatRepositoryImpl(locale = …)`
  through an Android factory with the same name and parameters.
- **feature/dashboard and app/src/main/play:** the 1.4.34 release notes.
- **CI:** `.github/workflows/build.yml`. **Docs:** CLAUDE.md and the roadmap.
- **Not in scope:**
  - Koin wiring for iOS (a later Phase 2 step);
  - `BaseExportStrategy.toTrimAmount()` in core:data (CSV/PDF export, part of the core:data split);
  - currency symbols and currency formatting (`CurrencyRepository`).

**Rollback:** revert the change's commits on `feature/kmp-migration`. The stored setting and the
file are unchanged, so nothing on devices needs migrating either way.
