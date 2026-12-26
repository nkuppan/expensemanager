# Tasks: add-ios-photos

## 1. Storage
- [x] 1.1 `IosImageStorageRepository` (Android's 512 px / 85 %, backup folders; save, delete) with `IosImageStorageRepositoryTest`
- [x] 1.2 Verify: `./gradlew spotlessApply :core:data:iosSimulatorArm64Test :core:data:testAndroidHostTest > build-log.txt 2>&1`

## 2. Picker
- [x] 2.1 iOS `rememberPlatformImagePicker()` (PHPicker, camera when available); Info.plist camera text
- [x] 2.2 Verify: `./gradlew :core:designsystem:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green
- [ ] 3.2 Phone: pictures and attachments unchanged
- [ ] 3.3 Simulator: category and account picture, transaction attachment, viewer, delete; survives a relaunch
- [ ] 3.4 `openspec validate add-ios-photos --strict`; archive
