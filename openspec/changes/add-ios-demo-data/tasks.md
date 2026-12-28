# Tasks: add-ios-demo-data

## 1. Shared demo data
- [x] 1.1 Generator and seeder to `:appshell` with platform functions; Android debug wiring; iOS `demoDataEnabled` under `#if DEBUG`
- [x] 1.2 Verify: `./gradlew spotlessApply :app:testDebugUnitTest assembleDebug assembleRelease :appshell:lintDebug :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 2. Final verification
- [ ] 2.1 iOS Debug: Settings → Developer → Load demo data fills the app in the current currency and language; an archive (Release) has no Developer section
- [ ] 2.2 Android debug: the same as before; `adb … DemoDataActivity -e currency INR -e lang hi` still works
- [ ] 2.3 `openspec validate add-ios-demo-data --strict`; archive
