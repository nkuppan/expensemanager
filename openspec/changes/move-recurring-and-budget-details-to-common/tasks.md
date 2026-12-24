# Tasks: move-recurring-and-budget-details-to-common

- [x] 1 Recurring list/edit and budget details to commonMain; Koin; app shell
- [x] 2 Verify: `./gradlew spotlessApply :feature:transaction:lintDebug :feature:transaction:testAndroidHostTest :feature:budget:lintDebug :feature:budget:testAndroidHostTest :feature:transaction:compileKotlinIosSimulatorArm64 :feature:budget:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug :app:testDebugUnitTest --continue > build-log.txt 2>&1`
- [ ] 3 Phone test: recurring list (search, delete), edit (date/time pickers, account and category pickers, save); budget details (chart, transactions); simulator: open each from Settings / Budgets
