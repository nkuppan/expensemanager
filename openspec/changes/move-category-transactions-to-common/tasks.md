# Tasks: move-category-transactions-to-common

- [x] 1 `PieChartView` and Vico to designsystem commonMain
- [x] 2 Category spending to commonMain; seams; Koin; app shell route and iOS tab
- [x] 3 Verify (together with move-transaction-list-to-common): `./gradlew spotlessApply :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :feature:category:lintDebug :feature:category:testAndroidHostTest :feature:transaction:lintDebug :feature:transaction:testAndroidHostTest :feature:category:compileKotlinIosSimulatorArm64 :feature:transaction:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug :app:testDebugUnitTest --continue > build-log.txt 2>&1`
- [ ] 4 Phone test: Categories tab (expense/income switch, donut and legend, percentages, open a category); budget details and dashboard category card unchanged; simulator: Categories tab
