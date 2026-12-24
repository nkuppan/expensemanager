# Tasks: make-budget-multiplatform

- [x] 1 Build file, sources to commonMain, detail screen and previews to androidMain
- [x] 2 Strings to composeResources; resource ids, UUID, java.time and core:common date helpers removed from shared code
- [x] 3 CLAUDE.md
- [ ] 4 Verify: `./gradlew spotlessApply :feature:budget:lintDebug :feature:budget:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 5 Phone test: Budgets list, create/edit (monthly and annual, month/year pickers, accounts and categories, delete, error snackbar), detail (gauge, spending by category, transactions), Home budget cards
