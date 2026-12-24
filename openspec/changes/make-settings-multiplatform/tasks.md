# Tasks: make-settings-multiplatform

- [x] 1 Build file, shared code to commonMain, backup & restore screens in androidMain
- [x] 2 Strings to composeResources; events use StringResource; tests updated
- [x] 3 CLAUDE.md
- [x] 4 Verify: `./gradlew spotlessApply :feature:settings:lintDebug :feature:settings:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 5 Phone test: Settings (theme, language, date/time format, share app, rate us, demo data), Preferences, Backup & restore (folder, backup now, share, Drive connect/backup/restore, restore from file)
