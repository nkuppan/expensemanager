# Tasks: add-ios-app-lock

## 1. Shared gate
- [x] 1.1 Timeout rule in commonMain with tests; lock screen and gate in `App()`; Android authenticator from `MainActivity`
- [x] 1.2 Verify: `./gradlew spotlessApply :appshell:lintDebug :app:testDebugUnitTest assembleDebug > build-log.txt 2>&1`

## 2. iOS
- [x] 2.1 iOS authenticator (`LAContext`); app-switcher blur; Info.plist; settings row text on iOS
- [x] 2.2 Verify: `./gradlew :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug bundleRelease :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green
- [ ] 3.2 Phone: lock on, background, return → prompt; screenshot blocking unchanged
- [ ] 3.3 Simulator (Features → Face ID → Enrolled / Matching): lock and unlock; app switcher blurred
- [ ] 3.4 `openspec validate add-ios-app-lock --strict`; archive
