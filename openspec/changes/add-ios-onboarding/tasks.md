# Tasks: add-ios-onboarding

## 1. Gate
- [x] 1.1 Landing from `GetOnboardingStatusUseCase`; lock and reminder tap only after onboarding
- [x] 1.2 Verify: `./gradlew spotlessApply :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 2. Final verification
- [ ] 2.1 Simulator, fresh install (delete the app first): onboarding opens; finishing it lands on Home; relaunch opens Home
- [ ] 2.2 `openspec validate add-ios-onboarding --strict`; archive
