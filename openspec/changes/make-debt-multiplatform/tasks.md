# Tasks: make-debt-multiplatform

- [x] 1 Build file, everything to commonMain, platform seams
- [x] 2 Strings to composeResources; resource ids, Intent, ActivityResult removed from shared code
- [x] 3 CLAUDE.md
- [ ] 4 Verify: `./gradlew spotlessApply :feature:debt:lintDebug :feature:debt:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 5 Phone test: Lent/Borrowed list (search, filters), person page (rename, delete, share reminder), entry (kinds, account, dates, contact picker, no-picker snackbar, discard dialog, delete)
