# Tasks: add-ios-auto-backup

## 1. iOS auto backup
- [x] 1.1 `IosAutoBackupRepository` (Documents/Backups, keep 7, settings, share)
- [x] 1.2 `SharedApp.runAutoBackupIfDue()`; on-open and foreground check; failure notification
- [x] 1.3 iOS tests (`IosAutoBackupTest`): due/not due, keeps the last 7 automatic, manual kept
- [x] 1.4 Verify: `./gradlew :core:data:iosSimulatorArm64Test :shared:iosSimulatorArm64Test > build-log.txt 2>&1`

## 2. App and screen
- [x] 2.1 BG task registered and scheduled from Kotlin (`IosAutoBackupRunner`, at `SharedApp.start()` in the app init); Info.plist (`BGTaskSchedulerPermittedIdentifiers`, file sharing keys)
- [x] 2.2 Auto backup screen to commonMain; folder row Android-only; route shared
- [x] 2.3 Verify: `./gradlew spotlessApply :feature:settings:lintDebug assembleDebug :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1` and the Xcode build

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug bundleRelease :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green
- [ ] 3.2 Phone: auto backup unchanged
- [ ] 3.3 Simulator: enable daily, relaunch → backup in Files; `e -l objc -- (void)[[BGTaskScheduler sharedScheduler] _simulateLaunchForTaskWithIdentifier:@"com.naveenapps.expensemanager.autobackup"]` runs it
- [ ] 3.4 `openspec validate add-ios-auto-backup --strict`; archive
