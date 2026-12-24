# Tasks: make-dashboard-multiplatform

- [x] 1 Build file, shared code to commonMain, Android screens in androidMain
- [x] 2 Strings and What's new arrays to composeResources; `checkReleaseNotes` and CLAUDE.md paths
- [x] 3 Seams: HomeText, ReminderScheduler.checkAndRestartReminder
- [x] 4 Verify: `./gradlew spotlessApply :feature:dashboard:lintDebug :feature:dashboard:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug checkReleaseNotes --continue > build-log.txt 2>&1`
- [ ] 5 Phone test: Home (cards, share banner, reminder banner, setup checklist, customise), notification centre (insights, What's new expand/collapse, dates)
