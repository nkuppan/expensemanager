# Tasks: make-reminder-multiplatform

- [x] 1 `ReminderScheduler` in core:repository; models to core:model; NotificationScheduler implements it
- [x] 2 feature:reminder build file, sources to commonMain, Android glue and previews to androidMain, iOS actual
- [x] 3 Strings to composeResources
- [x] 4 CLAUDE.md
- [ ] 5 Verify: `./gradlew spotlessApply :core:notification:compileDebugKotlin :feature:reminder:lintDebug :feature:dashboard:compileDebugKotlin :feature:onboarding:compileDebugKotlin :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 6 Phone test: Settings -> Reminder, switch on/off, change time, upcoming alerts switch, notification permission flow, last-run line, warnings
