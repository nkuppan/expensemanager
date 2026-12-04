# Tasks: move-designsystem-components-to-common

## 1. Dependencies and the Material 3 pin (D3, D4, D5)

- [x] 1.1 Catalog: `composeMultiplatformMaterial3 = "1.12.0-alpha03"`; `compose-mp-foundation`, `compose-mp-ui`, `compose-mp-animation`, `compose-mp-material3`, `compose-mp-material-iconsExtended` (1.7.3), `compose-mp-ui-test`
- [x] 1.2 core:designsystem: those as `api` in `commonMain`; `compose-mp-ui-test` in `iosTest`; strict constraint `androidx.compose.material3:material3` → `libs.versions.material3` on the Android API configuration, with a comment pointing to design D4
- [x] 1.3 Verify: `./gradlew :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency androidx.compose.material3:material3 assembleDebug :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true spotlessCheck > build-log.txt 2>&1` is green, selected material3 is 1.4.0, screenshots unchanged

## 2. Theme to commonMain (D2)

- [x] 2.1 Move `theme/*.kt` to `commonMain`; `BaseTheme` calls `internal expect fun SystemBarsEffect(isDarkTheme, colorScheme)`
- [x] 2.2 `androidMain/theme/SystemBarsEffect.android.kt` (today's code unchanged); `iosMain/theme/SystemBarsEffect.ios.kt` (no-op)
- [x] 2.3 Verify: `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :core:designsystem:compileKotlinIosSimulatorArm64 assembleDebug spotlessCheck > build-log.txt 2>&1` is green, screenshots unchanged

## 3. Em components and galleries to commonMain (D2)

- [x] 3.1 Move `em/*.kt` except `EmPreviews.kt` to `commonMain`; split `EmColorOf.kt`: the `AmountTone`/`BudgetStatus` overloads to `commonMain`, `emColorOf(@ColorRes)` to `androidMain/em/EmColorOfResource.kt`
- [x] 3.2 Move `gallery/ComponentGallery.kt` and `TokenGallery.kt` to `commonMain`; their `@EmPreviews` functions to `androidMain/gallery/GalleryPreviews.kt`
- [x] 3.3 Verify: `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :core:designsystem:compileKotlinIosArm64 :core:designsystem:compileKotlinIosSimulatorArm64 assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green, screenshots unchanged, no feature or `:app` file edited

## 4. iOS render test (D6)

- [x] 4.1 `iosTest/.../gallery/DesignSystemGalleryRenderTest.kt`: `TokenGallery` and `ComponentGallery` in light and dark, asserting known texts and the `EmptyItem` tag
- [x] 4.2 Verify: `./gradlew :core:designsystem:allTests > build-log.txt 2>&1` is green and the test report lists the 4 render tests on `iosSimulatorArm64`

## 5. Docs

- [x] 5.1 CLAUDE.md design system rule 7: theme and `Em*` live in `commonMain`; Android-only edges (`SystemBarsEffect`, `emColorOf(@ColorRes)`, `@EmPreviews`); the Material 3 pin and why; icons from JetBrains icons-extended; the iOS render test
- [x] 5.2 Roadmap: change 19a done, 19b next; follow-ups (iOS status bar style, icons-extended size on iOS, lift the Material 3 pin when CMP's material3 maps to a stable androidx release)

## 6. Final verification

- [x] 6.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 6.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; bundle within ±50 KB of 14,561,717 bytes
- [x] 6.3 iOS: `./gradlew :core:designsystem:allTests :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 >> build-log.txt 2>&1` passes
- [x] 6.4 Phone test, light and dark: status and navigation bars as before; Home cards, a list screen, a form with text fields and the Save bar, a delete confirmation sheet, a selection sheet, the bottom navigation and a snackbar all look and behave as in 1.4.36
- [x] 6.5 `openspec validate move-designsystem-components-to-common --strict` passes; then archive the change
