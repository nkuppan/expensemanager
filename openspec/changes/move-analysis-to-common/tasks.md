# Tasks: move-analysis-to-common

- [x] 1 Screens to commonMain; Vico to common; seams; theme dependency removed
- [x] 2 App shell route, iOS tab and Koin
- [x] 3 Verify: `./gradlew spotlessApply :feature:analysis:lintDebug :feature:analysis:testAndroidHostTest :feature:analysis:compileKotlinIosSimulatorArm64 :core:designsystem:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug :app:testDebugUnitTest --continue > build-log.txt 2>&1`
- [ ] 4 Phone test: Analysis tab (chart and axis labels, switch light/dark theme while on it, insights incl. weekday card, period comparison); simulator: Analysis tab
