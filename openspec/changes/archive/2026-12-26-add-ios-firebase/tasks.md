# Tasks: add-ios-firebase

## 1. Bridges
- [x] 1.1 Bridge interfaces; `IosAnalyticsRepository` with `AnalyticsPrivacy`; settings and crash flags through bridges; test with a fake bridge
- [x] 1.2 Verify: `./gradlew :shared:iosSimulatorArm64Test :core:data:iosSimulatorArm64Test > build-log.txt 2>&1`

## 2. App
- [x] 2.1 SPM Firebase in `project.yml`; Swift bridge implementations; `FirebaseApp.configure()`; dSYM phase; CI secret
- [ ] 2.2 Verify: the Xcode build with and without `GoogleService-Info.plist`

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green
- [ ] 3.2 Simulator: events in Firebase DebugView (no money parameters); a test crash appears in Crashlytics
- [ ] 3.3 `openspec validate add-ios-firebase --strict`; archive
