# Tasks: make-account-multiplatform

- [x] 1 Build file, sources to commonMain, previews and Toast to androidMain, unit tests to androidHostTest
- [x] 2 Strings and plurals to composeResources, error strings added
- [x] 3 AmountTone, AccountCreateError, Uuid, kotlin Random
- [x] 4 CLAUDE.md
- [ ] 5 Verify: `./gradlew spotlessApply :feature:account:lintDebug :feature:account:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 6 Phone test: Accounts list (summary colours, plural counts), create/edit (type, balance colour, photo, delete dialog with transaction count, save/delete error snackbar), re-order, account pickers in Filter/Export (empty selection message)
