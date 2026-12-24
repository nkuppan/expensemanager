# Tasks: make-export-multiplatform

- [x] 1 Build file, sources to commonMain, Android screen and previews to androidMain
- [x] 2 Strings to composeResources; UiText and Uri removed from state/events
- [x] 3 CLAUDE.md
- [ ] 4 Verify: `./gradlew spotlessApply :feature:export:lintDebug :feature:filter:lintDebug :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 5 Phone test: Settings -> Export: CSV and PDF, each date range, account selection, save-as picker, snackbar Share, device with no picker (shares from cache)
