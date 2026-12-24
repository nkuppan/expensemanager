# Tasks: make-onboarding-multiplatform

- [x] 1 Build file, shared code to commonMain, flow entry in androidMain
- [x] 2 Strings to composeResources; lottie-compose and the unused animation removed
- [x] 3 Seams: animationsEnabled, ReminderScheduler; CLAUDE.md, README
- [x] 4 Verify: `./gradlew spotlessApply :feature:onboarding:lintDebug :feature:onboarding:testAndroidHostTest :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 5 Verify after deleting the old setup screen: `./gradlew spotlessApply :feature:onboarding:lintDebug :feature:onboarding:compileKotlinIosSimulatorArm64 :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" assembleDebug --continue > build-log.txt 2>&1`
- [ ] 6 Phone test: fresh install → intro pages (animations on/off), goals, setup (currency, accounts), notifications (allow/deny, time), privacy link, skip/back
