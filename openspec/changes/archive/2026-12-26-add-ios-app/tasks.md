# Tasks: add-ios-app

## 1. App target
- [x] 1.1 `project.yml` real target (name, bundle id, iPhone only, launch screen, icon, localisations)
- [x] 1.2 Version task writing the xcconfig; pre-build step runs it
- [x] 1.3 Info.plist keys; privacy manifest; device-local store excluded from iCloud backup
- [ ] 1.4 Verify: the Xcode build; app opens on the simulator

## 2. Polish
- [ ] 2.1 iOS `SystemBarsEffect`; App Store link in the share text (`APP_STORE_ID`)
- [x] 2.2 Remove the smoke tabs and `SmokeData`; CI builds the app
- [x] 2.3 Verify: `./gradlew spotlessApply :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug bundleRelease :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green
- [ ] 3.2 iPhone (device): fresh install, onboarding, add/edit, budgets, reminder, backup/restore, app lock; light/dark; a non-English language
- [ ] 3.3 Archive build (`xcodebuild archive`) validates in Xcode Organizer
- [ ] 3.4 `openspec validate add-ios-app --strict`; archive
