# Tasks: make-designsystem-resources-multiplatform

## 1. Build convention (design D1)

- [x] 1.1 Version catalog: `composeMultiplatform = "1.12.2"` (matches the Compose BOM), plugin `org.jetbrains.compose`, `compose-multiplatform-gradlePlugin`, `compose-mp-runtime`, `compose-mp-components-resources`; build-logic `compileOnly` the plugin
- [x] 1.2 `KmpComposeConfigPlugin` (`naveenapps.plugin.kmp.compose`): Compose compiler, `org.jetbrains.compose`, resources settings, commonMain runtime + resources
- [x] 1.3 `KmpLibraryConfigPlugin`: `androidResources.enable` also when `src/commonMain/composeResources` exists
- [x] 1.4 Verify: `./gradlew assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 2. core:designsystem multiplatform, resources unchanged (D2)

- [x] 2.1 Build file: kmp.library + kmp.compose + di; Android-only dependencies in `androidMain`; Roborazzi properties and heap on `testAndroidHostTest`
- [x] 2.2 `src/main` → `src/androidMain` (Kotlin, manifest, res for now); `src/test` → `src/androidHostTest`; screenshot paths
- [x] 2.3 CI `design-system` job and CLAUDE.md: `:core:designsystem:testAndroidHostTest`
- [x] 2.4 Verify: `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :core:designsystem:compileKotlinIosSimulatorArm64 assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green, screenshots unchanged

## 3. Theme inlined (D4)

- [x] 3.1 `inter_variable.ttf` into `src/androidMain/res/font` for now (moves in 4.1); `EmFont.kt`: Inter `FontFamily` and the library's `Typography`
- [x] 3.2 `SystemBarsEffect`; `ExpenseManagerTheme`/`ExpenseManagerPreviewTheme` without `NaveenAppsTheme`
- [x] 3.3 Remove `com.naveenapps:designsystem`; declare what it leaked where compilation needs it
- [x] 3.4 Verify: `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green, screenshots unchanged

## 4. Resources to composeResources; icon names (D3, D5)

- [x] 4.1 Strings (16 languages), 55 drawables and Inter to `src/commonMain/composeResources`; `error_save_failed`/`error_delete_failed` to core:common `res`; Roboto deleted; `src/androidMain/res` gone
- [x] 4.2 core:designsystem code on `Res` (`stringResource`, `painterResource`, `Font`); `emIconFor` (commonMain) replaces `Context.getDrawable`; picker on `DrawableResource`, stores plain names
- [x] 4.3 The 22 feature/app files on `Res.drawable`
- [x] 4.4 `EmIconNamesTest` (commonTest) and `StringResourcesTest` (androidHostTest, against the pre-change Android strings kept as a test fixture)
- [x] 4.5 Verify (with 5.1 and 5.2, since `:app` doesn't compile without the widget change): `./gradlew :core:designsystem:allTests :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :app:testDebugUnitTest --tests "*WidgetIconsTest" assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green, screenshots unchanged

## 5. Widget icons; What's new (D6)

- [x] 5.1 `generateWidgetIcons` in `:app`, generated res folder; `iconResForName` with the shared name rule on the app's `R`
- [x] 5.2 `WidgetIconsTest` (app)
- [x] 5.3 What's new 1.4.36 (widget shows picked icons): `whats_new_1_4_36` in 16 languages, `WhatsNewRelease`, Play notes in 17 folders
- [x] 5.4 Verify: `./gradlew :app:testDebugUnitTest checkReleaseNotes assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green

## 6. Docs

- [x] 6.1 CLAUDE.md (module list, conventions, design system: `Res`, screenshot command, icon names, widget icons); roadmap

## 7. Final verification

- [x] 7.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 7.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; bundle about 1 MB smaller than 14 399 396 bytes (Roboto gone), give or take the Compose resources runtime
- [x] 7.3 iOS: `./gradlew :core:designsystem:allTests :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 >> build-log.txt 2>&1` passes
- [x] 7.4 Phone test, light and dark: fonts and status/navigation bars look as before; empty states show their illustrations; category and account icons show in lists and pickers; picking an icon survives a restart; switching the language in Settings changes design-system texts (dialog buttons, "View all") at once; the widget shows a picked icon
- [x] 7.5 `openspec validate make-designsystem-resources-multiplatform --strict` passes; then archive the change
