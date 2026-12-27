# Tasks: add-ios-release-fixes

## 1. Fixes
- [x] 1.1 Website instead of Play Store on iOS; Rate us via `APP_STORE_ID`
- [x] 1.2 `showsReleaseNotes` (Android true, iOS false)
- [x] 1.3 `IosCategoryDisplayNames`; `trackAppOpenEvent` on iOS; Home scroll frame; comments
- [x] 1.4 Verify: `./gradlew spotlessApply :feature:dashboard:testAndroidHostTest :feature:transaction:allTests :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug > build-log.txt 2>&1` and the Xcode build

## 2. Final verification
- [ ] 2.1 Simulator: Share app shows the website link; the bell has no release notes; searching a translated category name (German) finds its transactions; Home scrolls both ways
- [ ] 2.2 Android: the bell still lists the release notes with its dot
- [ ] 2.3 `openspec validate add-ios-release-fixes --strict`; archive
