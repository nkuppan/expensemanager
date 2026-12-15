# Tasks: move-remaining-designsystem-components-to-common

Before starting: commit the two attachment strings and `StringResourcesTest`'s 43 → 45 that are
in the working tree today, so this change starts from a clean 45-string baseline.

## 1. Dependencies (D5)

- [x] 1.1 Catalog: `composeMultiplatformLifecycle = "2.11.0"` (the version CMP 1.12.2 lists; built on androidx 2.11.0, so Android still selects the catalog's 2.11.1), `compose-mp-lifecycle-runtimeCompose`, `compose-mp-lifecycle-viewmodelCompose`, `koin-compose-viewmodel` (from the Koin BOM)
- [x] 1.2 core:designsystem `commonMain`: those, plus `coil-compose` and `project(":core:foundation")`, as `implementation`; `androidMain` keeps its androidx entries
- [x] 1.3 Verify: `./gradlew :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency androidx.lifecycle:lifecycle-runtime-compose assembleDebug :core:designsystem:compileKotlinIosSimulatorArm64 spotlessCheck > build-log.txt 2>&1` is green and the selected lifecycle is 2.11.1

## 2. Shared helpers and their equivalence tests (D3)

- [x] 2.1 core:foundation `commonMain` `PickerValues.kt`: `Long.toStartOfDayInstant()`, `Instant.monthNumberIn()`, `Instant.yearIn()`, `currentMonthNumber()`, `currentYear()`; `PickerValuesCommonTest` for zone, new-year and daylight-saving boundaries
- [x] 2.2 core:foundation `commonMain`: `Int.toColorHexString()` and `String.parseColorInt()` (Int-based, see "Found while applying"); common tests for both and the round trip
- [x] 2.3 `androidHostTest` `SharedHelpersEquivalenceTest` (core:designsystem): new vs core:common (`toExactStartOfTheDayInstant`, `toMonth`, `toYearInt`, `toColorString`, `toColorInt`) over every day of 2024 and 2026 in UTC, Asia/Kolkata, America/Los_Angeles, Pacific/Kiritimati, and over every picker colour plus other stored forms (lower case, alpha, names, invalid)
- [x] 2.4 Verify: `./gradlew :core:foundation:allTests :core:designsystem:testAndroidHostTest spotlessCheck > build-log.txt 2>&1` is green

## 3. Pure and Coil components to commonMain (D1)

- [x] 3.1 Move the "None" and "Coil 3" rows of design's table to `commonMain` (same packages), except `IconAndColorComponent` (moves in 4.1, see "Found while applying"); each file's `@Preview`/`@EmPreviews` functions go to `androidMain/<same path>Previews.kt`; `IconAndBackgroundView` uses `String.parseColorInt()`
- [x] 3.2 Move `AppDatePickerDialog` (`toStartOfDayInstant()`), `MonthPicker`, `YearPicker`, `ColorSelectionScreen` (`parseColorInt()`) the same way
- [x] 3.3 Verify: `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :core:designsystem:compileKotlinIosArm64 :core:designsystem:compileKotlinIosSimulatorArm64 assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green, screenshots unchanged, no feature or `:app` file edited

## 4. Lifecycle helpers, icon picker and image-picking hook (D5, D6)

- [x] 4.1 Move `IconAndColorComponent` (`Int.toColorHexString()`, `String.parseColorInt()`, `Color.White` for `android.R.color.white`), `ObserveAsEvents`, `IconSelectionScreen`, `IconSelectionViewModel`, `CommonViewModelModule` to `commonMain`; `BackHandler` becomes `expect` (signature unchanged): Android `actual` = today's `OnBackPressedDispatcher` code, iOS `actual` = Navigation Event's `NavigationBackHandler` (`navigationevent-compose` 1.1.0, iosMain only)
- [x] 4.2 `ImagePickerActions` to `commonMain`; `expect fun rememberPlatformImagePicker(...): ImagePickerActions?` (Android `actual` = the unchanged `rememberImagePickerActions`, iOS `actual` = `null`); `PhotoOptionsScreen` and `IconAndColorComponent` hide camera and gallery when those actions are null
- [x] 4.3 Verify: `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :core:designsystem:compileKotlinIosSimulatorArm64 assembleDebug :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" lintDebug spotlessCheck > build-log.txt 2>&1` is green

## 5. Strings, category names and the selection sheets (D2, D4)

- [x] 5.1 Add the 11 `category_*` and 5 sheet strings to `composeResources` in all 16 languages, copied from core:common and the features (`available_limit`'s `%s` becomes `%1$s`, the argument form Compose resources format); `StringResourcesTest` expects 61
- [x] 5.2 Move `CategoryDisplayName` to `commonMain` with a `defaultKey` → `Res.string.category_*` map; `CategoryNamesParityTest` compares the category names with core:common and the 5 sheet strings with feature:account and feature:category, per language
- [x] 5.3 Move `AccountItem`, `AccountItemDefaults`, `AccountSelectionScreen`, `CategoryItem`, `CategoryItemDefaults`, `CategorySelectionScreen` to `…designsystem.selection` (`commonMain`), reading `Res`; category search by `displayName()` text; their previews stay in the features (`<File>Previews.kt`), since they use the features' sample data
- [x] 5.4 Update the 7 callers' imports (two same-package multi-select files gain imports); the moved files are gone from the features; the 5 feature strings are kept (the multi-select screens and the account list use them) and covered by the parity test
- [x] 5.5 Verify: `./gradlew assembleDebug test lintDebug :core:designsystem:compileKotlinIosSimulatorArm64 spotlessCheck --continue > build-log.txt 2>&1` is green

## 6. iOS render test and gallery (D7)

- [x] 6.1 `ComponentGallery`: new "Selection sheets" block (account and category sheets at a fixed height, a credit account, a built-in category stored as "Seeded food") and an attachment strip (thumbnail + add tile); the date and time pickers open their own dialog window, so they get `PlatformPiecesRenderTest` (iosTest) instead, with a check that `rememberPlatformImagePicker` is `null` on iOS
- [x] 6.2 Re-record the gallery screenshots (`-Proborazzi.test.record=true`); the diff only adds those sections
- [x] 6.3 `DesignSystemGalleryRenderTest` finds "Select Account", "Select Category", "Credit Card" and "Food" (the built-in name read through `Res`), and not the stored "Seeded food"
- [x] 6.4 Verify: `./gradlew :core:designsystem:allTests :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true > build-log.txt 2>&1` is green and the report lists `DesignSystemGalleryRenderTest` and `PlatformPiecesRenderTest` on `iosSimulatorArm64`

## 7. Docs

- [x] 7.1 CLAUDE.md design system rule 8: which components are shared now, the selection package, the image-picker hook, the category-name copies and their parity test, what stays in `androidMain` and why
- [x] 7.2 Roadmap: 19b done; 20 (navigation + display text) next; 21 the transaction form

## 8. Final verification

- [x] 8.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 8.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; bundle within ±50 KB of the 1.4.38 bundle
- [x] 8.3 iOS: `./gradlew :core:foundation:allTests :core:designsystem:allTests :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 >> build-log.txt 2>&1` passes
- [x] 8.4 Phone test, light and dark, in English and one other language: add/edit transaction (date picker, time picker, Select Account, Select Category with search on a built-in name, attachments add/view/remove, back with unsaved changes), budget create (month and year pickers, multi-select accounts and categories), category create (icon, colour, photo), accounts reorder; all as in 1.4.38
- [x] 8.5 `openspec validate move-remaining-designsystem-components-to-common --strict` passes; then archive the change
