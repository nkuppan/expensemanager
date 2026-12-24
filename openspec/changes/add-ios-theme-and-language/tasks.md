# Tasks: add-ios-theme-and-language

- [x] 1 `IosThemeRepository`, `IosLocaleRepository`, shared `APP_LOCALES`
- [x] 2 iOS: theme in `SharedScreens.app()`, Settings language row opens iOS Settings, `CFBundleLocalizations`
- [x] 3 Verify: `./gradlew spotlessApply :core:data:testAndroidHostTest :feature:settings:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug :app:testDebugUnitTest --continue > build-log.txt 2>&1`, then the smoke app build (xcodegen + xcodebuild)
- [ ] 4 Phone: language list and theme unchanged on Android. Simulator: Settings opens; Theme Light/Dark/System switches the app (and status bar); Language opens iOS Settings, picking German relaunches the app in German
