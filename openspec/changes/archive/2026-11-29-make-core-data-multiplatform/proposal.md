# Proposal: make-core-data-multiplatform

## Why

core:data holds the repository implementations, and it's the last Android-only layer between the
shared modules and the UI. About 20 of its 43 files are already plain Kotlin over the DAOs and the
settings stores:
- accounts, budgets, categories, currency, debts, recurring transactions, reminder time,
  settings and transactions;
- the mappers and the country DTO.

They compile only for Android because the module does. The rest is Android by nature: Firebase,
locale and theme, share, image storage, device info, date-range labels, CSV/PDF export, backup,
and the country JSON asset.

Decisions 29 Nov:
- the core:data split is three changes, with the repositories first, then the cross-platform
  backup format (change 12), then export (change 13);
- core:data is converted in place, like the other modules.

## What Changes

- **core:data becomes Kotlin Multiplatform** (`naveenapps.plugin.kmp.library`). Package names
  stay the same, so the Koin modules and every consumer keep their imports.
- **To `commonMain`** (moved with `git mv`):
  - `AccountRepositoryImpl`, `BudgetRepositoryImpl`, `CategoryRepositoryImpl`,
    `CurrencyRepositoryImpl`, `DebtRepositoryImpl`, `RecurringTransactionRepositoryImpl`,
    `ReminderTimeRepositoryImpl`, `SettingsRepositoryImpl`, `TransactionRepositoryImpl`;
  - all mappers, and `dto/CountryResponseDto.kt`.
- **To `androidMain`**, unchanged: the Koin modules, Firebase/analytics/feedback, locale, theme,
  share, image storage, device info, version check, calendar weeks, shared receipt, date-range
  labels, country assets, backup, auto backup, export, and `utils/CurrencyExt.kt`. Also the
  resources (strings in 16 languages) and `countries.json`.
- **Two small changes so the moved code compiles for iOS:**
  - the four "not found" results use `NoSuchElementException("<thing> <id> not found")` instead of
    the JVM-only `KotlinNullPointerException`; no caller looks at the exception type or message;
  - `@VisibleForTesting` on one `CurrencyRepositoryImpl` member becomes `internal`.
- **Build:** `naveenapps.plugin.kmp.library` turns on Android resources, and resources in host
  tests, for modules with `src/androidMain/res` or `src/androidMain/assets`. core:data's
  Robolectric tests read strings and run in `androidHostTest`, as the Android library ran them in
  `test`.
- **Tests:**
  - core:data's tests (Robolectric and JVM) move to `src/androidHostTest`, with assertions
    unchanged.
  - New `RepositoryRoundTripTest` (`iosTest`): on a real iOS database, accounts, categories and a
    transaction saved through the repositories read back as the same domain models, a filtered
    query returns them, and debts and budgets round-trip.
- **CI:** `shared-ios` adds `:core:data:allTests`. **Docs:** CLAUDE.md and the roadmap.

**User-visible impact:** none.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `shared-code-boundaries`: core:data is a multiplatform module, with shared repositories and
  Android-only services.
- `kmp-build`:
  - CI's `shared-ios` job includes core:data;
  - KMP modules with Android resources get them in the build and in host tests.

## Impact

- **core/data:** the build file; sources split between `src/commonMain` and `src/androidMain`;
  `res` and `assets` move under `src/androidMain`; tests move to `src/androidHostTest`; new
  `src/iosTest`.
- **build-logic:** `KmpLibraryConfigPlugin`, for Android resources and resources in host tests.
- **CI:** `.github/workflows/build.yml`. **Docs:** CLAUDE.md and the roadmap.
- **Not in scope:**
  - the backup format (change 12) and export (change 13);
  - a logger interface, since all `android.util.Log` users stay in `androidMain` for now;
  - iOS implementations of the Android services (Phase 4);
  - Koin on iOS (a later Phase 2 step).

**Rollback:** revert the change's commits on `feature/kmp-migration`. No stored data changes.
