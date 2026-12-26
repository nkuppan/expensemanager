# Tasks: add-ios-user-properties

## 1. Shared tracker and iOS
- [x] 1.1 Tracker in `:appshell` commonMain behind `UserPropertiesPlatform`; Android answers; common bucket test
- [x] 1.2 iOS answers and runner
- [x] 1.3 Verify: `./gradlew spotlessApply :appshell:allTests :app:testDebugUnitTest assembleDebug :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 2. Final verification
- [ ] 2.1 Firebase DebugView on the simulator: the user properties appear with the same values as on Android; no money values
- [ ] 2.2 `openspec validate add-ios-user-properties --strict`; archive
