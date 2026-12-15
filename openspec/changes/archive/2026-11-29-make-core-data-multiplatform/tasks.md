# Tasks: make-core-data-multiplatform

## 1. core:data to Kotlin Multiplatform (design D1, D3, D4)

- [x] 1.1 `KmpLibraryConfigPlugin`: `androidResources { enable = true }` and `withHostTest { isIncludeAndroidResources = true }` for modules with `src/androidMain/res` or `src/androidMain/assets`
- [x] 1.2 `core/data/build.gradle.kts`: `naveenapps.plugin.kmp.library` + `kotlin("plugin.serialization")`; commonMain: core:model, core:repository, core:database, core:datastore, core:foundation, core:settings, coroutines, datetime, serialization, Room 3 runtime; androidMain: core:common, Firebase, Play review, exifinterface, opencsv, appcompat, core-ktx, DataStore preferences, Koin; androidHostTest: core:testing, Robolectric (and what the tests use today)
- [x] 1.3 `git mv`: the 9 repositories, mappers and DTO to `src/commonMain`; everything else, `res` and `assets` to `src/androidMain`; tests to `src/androidHostTest`; manifest handled per the KMP plugin
- [x] 1.4 Verify: `./gradlew :core:data:testAndroidHostTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green with the same test count as before (core:data: 140 + backup/export tests), including `CountriesJsonTest`, `DateRangeFilterRepositoryImplTest` and `ThemeRepositoryImplTest` (if assets aren't packaged, stop and ask about D3's fallback)

## 2. iOS (design D2, D4)

- [x] 2.1 The 4 `KotlinNullPointerException()` → `NoSuchElementException("… not found")`; `@VisibleForTesting` in `CurrencyRepositoryImpl` → `internal`; any other JVM API the iOS compile finds, replaced and listed
- [x] 2.2 `RepositoryRoundTripTest` (iosTest): accounts, categories and a transaction through the repositories; a filtered transaction query; a budget with accounts and categories; a debt person with an entry; all read back as equal domain models
- [x] 2.3 `.github/workflows/build.yml`: `:core:data:allTests` in `shared-ios`
- [x] 2.4 Verify: `./gradlew :core:data:allTests > build-log.txt 2>&1` passes on `iosSimulatorArm64` and the Android host

## 3. Docs

- [x] 3.1 CLAUDE.md: core:data is KMP (which code is common, which is Android-only, where new repositories go), commands list
- [x] 3.2 Update `claude/kmp-migration-roadmap.md` (change 11; changes 12 and 13 next)

## 4. Final verification

- [x] 4.1 Full Android build: `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 4.2 iOS: `allTests` for every shared module (core:foundation, core:model, core:repository, core:domain, core:datastore, core:database, core:settings, core:data, :shared) passes
- [x] 4.3 Smoke test on an Android device over the previous build: Home, transactions (add, edit, filter by date range), accounts, categories, budgets, debts and recurring work; the currency and country pickers list countries; theme and language switch; export to CSV and PDF; make and restore a backup
- [x] 4.4 `openspec validate make-core-data-multiplatform --strict` passes; then archive the change
