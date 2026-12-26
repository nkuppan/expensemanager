# Tasks: add-ios-notification-taps

## 1. Shared targets
- [x] 1.1 `NotificationOpenSource` to commonMain; `notificationTapFor(kind)` with `NotificationTapTest`
- [x] 1.2 Verify: `./gradlew spotlessApply :core:notification:allTests :app:testDebugUnitTest assembleDebug > build-log.txt 2>&1`

## 2. iOS taps
- [x] 2.1 `kind` in `userInfo`; delegate `didReceiveNotificationResponse`; pending tap until the shell is up; analytics source
- [x] 2.2 Verify: `./gradlew :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1`

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug > build-log.txt 2>&1` green
- [ ] 3.2 Phone: the reminder still opens the form; other notifications open the app
- [ ] 3.3 Simulator: reminder tap opens the form (cold and warm start); a budget alert opens the app
- [ ] 3.4 `openspec validate add-ios-notification-taps --strict`; archive
