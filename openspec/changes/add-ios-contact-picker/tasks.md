# Tasks: add-ios-contact-picker

- [x] 1 Seam, action, view model, iOS picker, iOS `ContactRepository`
- [x] 2 Verify: `./gradlew spotlessApply :feature:debt:lintDebug :feature:debt:testAndroidHostTest :feature:debt:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug --continue > build-log.txt 2>&1`
- [ ] 3 Phone: pick a contact on a new debt (existing and new person) as before. Simulator: Debts → add → pick from contacts fills the name; cancel does nothing
