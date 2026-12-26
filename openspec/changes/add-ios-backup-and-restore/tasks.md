# Tasks: add-ios-backup-and-restore

## 1. iOS backup
- [x] 1.1 `IosBackupRepository.backupData/protectBackup` (snapshot, zip with files, encrypt)
- [x] 1.2 `IosBackupRepositoryTest`: back up, restore after the swap, rows and images back
- [x] 1.3 Verify: `./gradlew :core:data:iosSimulatorArm64Test > build-log.txt 2>&1`

## 2. iOS restore
- [x] 2.1 Decode, validate, swap in process (`SharedApp` restart hook); rollback on failure
- [x] 2.2 iOS tests: an Android fixture decodes; a broken file keeps the old data; newer schema rejected
- [x] 2.3 Verify: `./gradlew :core:data:iosSimulatorArm64Test :shared:iosSimulatorArm64Test > build-log.txt 2>&1`

## 3. Shared screens
- [x] 3.1 Restore screen and backup components to commonMain; picker and restart seams; route shared (the Auto backup screen moves in add-ios-auto-backup)
- [x] 3.2 Verify: `./gradlew spotlessApply :feature:settings:lintDebug :feature:settings:testAndroidHostTest assembleDebug :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1`

## 4. Final verification
- [ ] 4.1 `./gradlew spotlessApply test lintDebug assembleDebug bundleRelease :core:data:connectedAndroidDeviceTest :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green (`BackupCompatibilityTest` included)
- [ ] 4.2 Phone: backup, protect, restore unchanged; an iOS-made backup restores on Android
- [ ] 4.3 Simulator: backup to Files, restore it, restore an Android backup (with images), wrong passphrase message
- [ ] 4.4 `openspec validate add-ios-backup-and-restore --strict`; archive
