# Tasks: add-shared-app-shell

## 1. Multiplatform navigation (D1, D4)

- [x] 1.1 Catalog: `jetbrains-navigation-compose` 2.10.0-rc01; core:navigation `commonMain` `api` it, drop androidx navigation from `androidMain`
- [x] 1.2 Move `handleNavigationCommands` and helpers to `commonMain`, unchanged
- [x] 1.3 Verify: `./gradlew :core:navigation:allTests assembleDebug :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" --continue > build-log.txt 2>&1`; `:app:dependencyInsight --dependency androidx.navigation:navigation-compose` shows 2.10.0

## 2. `:appshell` module (D2, D3, D5, D6)

- [x] 2.1 Module with `naveenapps.plugin.kmp.library` + `.kmp.compose` + lint; depends on every feature, core:navigation, core:designsystem
- [x] 2.2 `App()`, `PlatformShell`, shared route registration, screen-view listener (moved from `MainScreen`)
- [x] 2.3 `HomeScreen`, `HomeViewModel` (`ReminderScheduler`), bottom bar with Compose resources (16 languages, 4 icons); `:app`'s copies deleted in 3.1
- [x] 2.4 Verify: `./gradlew spotlessApply :appshell:compileAndroidMain :appshell:lintDebug :appshell:compileKotlinIosSimulatorArm64 --continue > build-log.txt 2>&1`

## 3. Android hosts `App()` (D3, D5)

- [x] 3.1 `:app`: `AndroidShell` (Android-only routes, Home tabs, reminder primer overlay); `MainScreen` keeps theme input and intent-driven navigation through `onNavController`; `HomeScreen.kt` deleted
- [x] 3.2 Route registration test in `:app` (Robolectric): the 32 routes of `SHARED_ROUTES` + `PLATFORM_ROUTES` each resolve to a destination, none twice
- [x] 3.3 Verify: `./gradlew spotlessApply lintDebug testDebugUnitTest testAndroidHostTest assembleDebug --continue > build-log.txt 2>&1`

## 4. iOS (D7)

- [x] 4.1 `IosShell` (placeholder screen for Android-only routes and tabs), no-op `ActivityComponentProvider`; `SharedScreens.app()`; `:shared` depends on `:appshell`
- [x] 4.2 Smoke app "App" tab; `IosKoinGraphTest` resolves the shell's view models
- [x] 4.3 Verify: `./gradlew :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1`, then `cd iosApp && xcodegen && xcodebuild -project ExpenseManagerSmoke.xcodeproj -scheme ExpenseManagerSmoke -destination 'generic/platform=iOS Simulator' build`

## 5. Docs

- [x] 5.1 CLAUDE.md: `:appshell` module entry, Navigation section (one shared `NavHost`, platform destinations), CI `shared-ios` adds `:appshell`
- [x] 5.2 Roadmap (project doc)

## 6. Final verification

- [x] 6.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` green
- [x] 6.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1`; size within ±100 KB of the previous build
- [x] 6.3 Phone test: every bottom-bar tab; back arrow and gesture across list/create/detail screens; double back tap; onboarding clear/reset; quick add from the widget and launcher shortcut; receipt shared from another app; auto-backup failure notification; screen names in Firebase DebugView
- [x] 6.4 Simulator: the "App" tab scenario in `specs/ios-app`
- [x] 6.5 `openspec validate add-shared-app-shell --strict`; archive
