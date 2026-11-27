# Tasks: make-core-settings-multiplatform

## 1. core:settings to Kotlin Multiplatform (design D1, D3, D4, D6)

- [x] 1.1 `core/settings/build.gradle.kts`: `naveenapps.plugin.kmp.library`; commonMain: DataStore preferences core, kotlinx-coroutines-core; androidMain: DataStore preferences, AppCompat, Koin; iosMain: `project(":core:datastore")`
- [x] 1.2 `git mv` into `src/commonMain` (`NumberFormatType`, interfaces, `NumberFormatSettingRepositoryImpl`, `NumberFormatSettingsDatastore`) and `src/androidMain` (Koin module, without the duplicated registration); manifest removed
- [x] 1.3 `NumberFormatRepositoryImpl` to `commonMain` on `LocaleNumberFormats` (same rules and parse order); `JavaLocaleNumberFormats` in androidMain; `ApplicationNumberFormatter` internal; the Android factory `NumberFormatRepositoryImpl(locale, numberFormatSettingRepository, coroutineScope)` for existing callers; `@Volatile` setting field
- [x] 1.4 Verify: `./gradlew :core:settings:testAndroidHostTest :core:data:testDebugUnitTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green; core:data's `NumberFormatRepositoryImplTest` still passes unchanged

## 2. Locale per call and the contract test (design D2, D5)

- [x] 2.1 `NumberFormatRepositoryImpl` takes a locale provider and caches formats per locale; Android default provider: `AppCompatDelegate.getApplicationLocales()` first, else `Locale.getDefault()`; Koin uses it
- [x] 2.2 `NumberFormatContractTest` (commonTest) with `expect fun localeFormatsFor(tag)`: the existing cases (5 locales, 8 values, both settings, scientific notation, `.` in DE, grouped input, invalid input, display decimals) plus "a locale change applies to the next call"; JVM `actual` in androidHostTest; remove core:data's `NumberFormatRepositoryImplTest`
- [x] 2.3 `StoreRoundTripTest` (commonTest): both settings written and read back on a temporary file
- [x] 2.4 Verify: `./gradlew :core:settings:testAndroidHostTest :core:data:testDebugUnitTest test assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 3. iOS (design D1, D6)

- [x] 3.1 `NSLocaleNumberFormats` (iosMain): NSNumberFormatter decimal style, grouping flag, fraction digits, half-even, not lenient; `createNumberFormatRepository()` with `NSLocale.currentLocale` and the settings file through `createDataStore("expense_manager_settings")`
- [x] 3.2 iOS `actual fun localeFormatsFor(tag)` and the temporary DataStore path for the store test
- [x] 3.3 `.github/workflows/build.yml`: `:core:settings:allTests` in `shared-ios`
- [x] 3.4 Verify: `./gradlew :core:settings:allTests > build-log.txt 2>&1`: the contract and store tests pass on `iosSimulatorArm64` and the Android host

## 4. Release notes and docs (design D7)

- [x] 4.1 `whats_new_1_4_34` in the 16 `feature/dashboard` `strings.xml` files and `WhatsNewRelease("1.4.34", …)` at the top of `WhatsNewReleases.kt`; the same line in the 17 `app/src/main/play/release-notes/*/default.txt`
- [x] 4.2 CLAUDE.md: core:settings is KMP (source sets, `LocaleNumberFormats`, current locale per call), commands list
- [x] 4.3 Update `claude/kmp-migration-roadmap.md` (change 10; release-notes version to check at merge)
- [x] 4.4 Verify the 1.4.34 notes with the same checks as `checkReleaseNotes` (which only checks the current version, 1.4.33, until CI bumps it): the array in the default `strings.xml`, every item in the en-US Play notes, the version in `WhatsNewReleases.kt`; plus the array in all 16 `strings.xml` files. Spotless runs in 5.1

## 5. Final verification

- [x] 5.1 Full Android build: `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 5.2 iOS: `./gradlew :core:foundation:allTests :core:model:allTests :core:repository:allTests :core:domain:allTests :core:datastore:allTests :core:database:allTests :core:settings:allTests :shared:allTests >> build-log.txt 2>&1` passes
- [x] 5.3 Smoke test on an Android device, installed over the previous build: the number-format setting is kept; in English, an amount shows as before (with and without the comma setting); switch the app language to German (Settings → Language) without restarting: Home, a transaction and the amount field show "1.234,5"-style separators, and typing "12,5" or "12.5" saves 12.5; switch back to System default: separators follow the phone's language again; the bell shows the 1.4.34 note
- [x] 5.4 `openspec validate make-core-settings-multiplatform --strict` passes; then archive the change
