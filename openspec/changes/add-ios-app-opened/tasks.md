# Tasks: add-ios-app-opened

## 1. Shared rule and iOS
- [x] 1.1 `AppOpenTracker` in commonMain with tests; `MainViewModel` delegates
- [x] 1.2 `IosAppOpenTracker`: launch, notification taps, background and front
- [x] 1.3 Verify: `./gradlew spotlessApply :appshell:allTests :app:testDebugUnitTest assembleDebug :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 2. Final verification
- [ ] 2.1 Simulator with Firebase DebugView: `app_opened` with `launcher` at launch, `resume` after 30 s away, none after the Face ID sheet; a tapped reminder reports `reminder`
- [ ] 2.2 `openspec validate add-ios-app-opened --strict`; archive
