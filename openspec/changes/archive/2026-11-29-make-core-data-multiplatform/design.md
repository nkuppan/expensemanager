# Design: make-core-data-multiplatform

## Context

- **core:data** is an Android library: Koin, kotlinx.serialization, Room 3 runtime, Robolectric
  tests. It has 43 main files, strings in 16 languages (`R.string` in `ThemeRepositoryImpl` and
  `DateRangeFilterRepositoryImpl`), and `assets/countries.json`.
- **Already plain Kotlin:** the nine repositories and the mappers/DTO listed in the proposal.
  - They import only shared modules (core:model, core:repository, core:database,
    core:datastore, core:foundation, core:settings), coroutines, kotlinx-datetime and
    kotlinx.serialization.
  - Four of them create `KotlinNullPointerException()` (JVM-only) for "not found".
  - `CurrencyRepositoryImpl` uses `androidx.annotation.VisibleForTesting`, which isn't in the
    catalog as a multiplatform artifact.
- **Android-only, with Android APIs:** `SharedReceiptRepositoryImpl` (`java.util.concurrent`
  atomics) and `CalendarWeeksRepositoryImpl` (`java.util.Calendar`, locale first day of week).
  They stay Android; the iOS versions come later.
- **Tests:** 12 Robolectric/JVM test classes plus `backup/` and `export/` tests. In-memory Room
  databases use `AndroidSQLiteDriver` under Robolectric.

## Goals / Non-Goals

**Goals:**
- The data-backed repositories compile and work on iOS, unchanged on Android.
- No consumer import changes; Android services keep working exactly as before.
- A real iOS database round trip through the repositories, not just the DAOs.

**Non-Goals:**
- Backup and export, which are changes 12 and 13.
- iOS versions of Firebase, locale, theme, share, images, device info and country data.
- Koin on iOS; a logging abstraction.

## Decisions

### D1. Split by file, not by rewriting
- Files that are already plain Kotlin move to `commonMain` with `git mv`; everything else moves
  to `androidMain`.
- No class is split in two. An Android-only dependency of a shared class would have had to go
  behind an interface first, but none of the nine repositories has one.
- `SharedReceiptRepositoryImpl` and `CalendarWeeksRepositoryImpl` could be ported (common
  atomics, a first-day-of-week lookup), but they serve Android-only flows today, so they wait for
  iOS.

### D2. "Not found" without `KotlinNullPointerException`
- `Resource.Error(KotlinNullPointerException())` becomes
  `Resource.Error(NoSuchElementException("Account $id not found"))`, and the same for budget,
  category and transaction.
- Callers in features match `is Resource.Error` and either ignore the exception or show a fixed
  string resource; none reads its type or message.
- core:domain made the same move in change 4 (`FindTransactionByIdUseCase`).

### D3. Android resources and assets in a KMP module
- AGP's KMP plugin has Android resources off by default (found in change 8).
- `naveenapps.plugin.kmp.library` turns on `androidResources` when the module has
  `src/androidMain/res` or `src/androidMain/assets`, and sets
  `withHostTest { isIncludeAndroidResources = true }` too. Robolectric needs that to load the
  strings used in `DateRangeFilterRepositoryImplTest` and `ThemeRepositoryImplTest`.
- The R package stays `com.naveenapps.expensemanager.core.data` (namespace from the module
  path), so `import com.naveenapps.expensemanager.core.data.R` keeps working.

*Risk:* the KMP plugin may not pick up `src/androidMain/assets`. Then `CountriesJsonTest` and the
country list fail. The fallback, decided in group 1 if needed: read `countries.json` as a Java
resource from `src/androidMain/resources`. Same file and loader in tests and the app; I'll ask
before switching.

### D4. Tests stay JVM; iOS gets a repository round trip
- The existing tests move to `src/androidHostTest` unchanged. They run with Robolectric and
  `AndroidSQLiteDriver`, as before.
- `RepositoryRoundTripTest` (`iosTest`) builds the repositories by hand over
  `createExpenseManagerDatabase(temp dir)`:
  - save two accounts, two categories and an expense, then read them back as domain models;
  - a filtered query by account, category, type and date range returns the expense with its
    category and account;
  - a budget with accounts and categories round-trips;
  - a debt person and an entry round-trip.
- This checks the mappers, `DateConverter` and the filtered SQL on iOS.

## Risks / Trade-offs

- **Assets not packaged by the KMP plugin** → D3 fallback, asked first.
- **Robolectric under the KMP host test setup** (manifest, resources) → host tests get Android
  resources (D3). Group 1's verify runs every core:data test.
- **Koin modules reference classes now in `commonMain`** → same packages and names; the Android
  compilation sees `commonMain`.
- **A shared repository uses a JVM API that only the iOS compile finds** → group 2 compiles core:data
  for iOS before the round-trip test; anything found is replaced with the common equivalent and
  listed in the archive notes.

## Migration Plan

1. Group 1: the KMP conversion, file moves, resources/assets, tests in `androidHostTest`; Android green.
2. Group 2: the iOS compile (D2 and the annotation), `RepositoryRoundTripTest`, CI.
3. Docs, then final verification, including a phone smoke test across the data screens.

**Rollback:** revert the commits. No data changes.

## Found while applying

- **D3:** AGP's KMP plugin merges `src/androidMain/assets` once Android resources are enabled;
  `countries.json` is in the APK, so the fallback wasn't needed. `CountriesJsonTest` read the
  file by its old path (`src/main/assets`) and was updated.
- **iOS tests:** the module needed `kotlinx-coroutines-test` in `commonTest` (the JVM tests got
  it through core:testing), and `-lsqlite3` for its iOS binaries. Any iOS binary that links
  core:database needs that flag; `naveenapps.plugin.room` only adds it for core:database, so
  core:data sets it in its build file (CLAUDE.md now says so).
- **D2:** the iOS compile found nothing beyond the planned two edits
  (`KotlinNullPointerException`, `@VisibleForTesting`).
- Tests: core:data 134/134 on the JVM, `RepositoryRoundTripTest` 5/5 on the simulator.
