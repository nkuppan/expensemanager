# Tasks: make-navigation-interface-multiplatform

## 1. core:navigation to Kotlin Multiplatform (D1, D2, D4, D5)

- [x] 1.1 Build file: `naveenapps.plugin.kmp.library`, `kotlin("plugin.serialization")`; `commonMain` serialization, coroutines, Koin core; `androidMain` `api(libs.androidx.navigation.compose)`; drop core:designsystem
- [x] 1.2 Move the five files to `commonMain`; `NavigateToRoute(route, clearBackStack)`; `navigateAndClearBackStack` sets it; remove `navControllerFlow`
- [x] 1.3 Verify: `./gradlew :core:navigation:compileKotlinIosArm64 :core:navigation:compileKotlinIosSimulatorArm64 :core:navigation:compileAndroidMain spotlessCheck > build-log.txt 2>&1` is green

## 2. Android handler and tests (D3)

- [x] 2.1 `androidMain/…/NavControllerCommands.kt`: `suspend fun AppComposeNavigator.handleNavigationCommands(navController)` and the `NavController` helpers, moved; `clearBackStack` → `navOptions { popUpTo(0) }`; `MainScreen` imports it
- [x] 2.2 `NavigatorCommandsTest` (`commonTest`): each call emits the expected command; `resetBackStackTo(emptyList())` emits nothing
- [x] 2.3 Verify: `./gradlew :core:navigation:allTests assembleDebug :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" lintDebug spotlessCheck --continue > build-log.txt 2>&1` is green

## 3. Docs

- [x] 3.1 CLAUDE.md: core:navigation is Kotlin Multiplatform (interface and routes shared, handler Android); Navigation section's `handleNavigationCommands` note
- [x] 3.2 Roadmap (project doc): 20b done, 21 next

## 4. Final verification

- [x] 4.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 4.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; bundle within ±50 KB of 14,651,781 bytes
- [x] 4.3 iOS: `./gradlew :core:navigation:allTests :core:designsystem:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 >> build-log.txt 2>&1` passes
- [x] 4.4 Phone test: open and close screens with the back arrow and the back gesture; a fast double back tap doesn't crash; finish the onboarding flow (`navigateAndClearBackStack`: Home, and back leaves the app); with a fresh install, finish onboarding through its "add your first expense" path if shown (`resetBackStackTo`: add transaction over Home); all as in 1.4.38. (The result commands have no callers today; `NavigatorCommandsTest` covers what they emit.)
- [x] 4.5 `openspec validate make-navigation-interface-multiplatform --strict` passes; then archive the change
