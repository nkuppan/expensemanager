# Tasks: move-dashboard-screen-to-common

- [x] 1 `DashboardScreen` to commonMain; `DashboardPlatform.kt` seams with Android and iOS actuals; `dateRangeNameWithDates`
- [x] 2 iOS: `IosAutoBackupRepository`, `IosShell` Home tab
- [x] 3 Verify: `./gradlew spotlessApply :feature:dashboard:lintDebug :feature:dashboard:testAndroidHostTest :feature:dashboard:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug :app:testDebugUnitTest --continue > build-log.txt 2>&1`
- [ ] 4 Phone test: Home looks and behaves as before (summary period label, share banner, reminder banner, setup checklist, backup warning); simulator: Home tab shows the dashboard
