# Tasks: move-transaction-list-to-common

- [x] 1 List files to commonMain, previews to androidMain, date seams, `CategoryDisplayNames` split, Koin module
- [x] 2 App shell: route shared; iOS tab and bindings
- [x] 3 Verify: `./gradlew spotlessApply :feature:transaction:lintDebug :feature:transaction:testAndroidHostTest :feature:transaction:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug :app:testDebugUnitTest --continue > build-log.txt 2>&1`
- [ ] 4 Phone test: Transactions tab and the list route (day headers in two languages, search incl. translated category names, amount filter, delete + undo, filter bar); simulator: Transactions tab
