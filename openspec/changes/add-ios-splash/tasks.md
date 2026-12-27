# Tasks: add-ios-splash

## 1. Splash and settings
- [x] 1.1 Launch screen assets; `SplashView` until `onReady`; `DateTimeDisplaySettings` bound on iOS
- [x] 1.2 Verify: `./gradlew spotlessApply :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 2. Final verification
- [ ] 2.1 Simulator: green splash with the wallet from tap to the first screen, no white frame, light and dark; Settings → Date format changes the dates on Home
- [ ] 2.2 `openspec validate add-ios-splash --strict`; archive
