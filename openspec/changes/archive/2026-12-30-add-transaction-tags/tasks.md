# Tasks: add-transaction-tags

The agent session couldn't run Gradle. Checked there: ktlint 1.8.0 on every changed Kotlin file; the
shared code type-checked with Kotlin 2.4.21 against stubs of the libraries, with no new error; the tag
name, export and filter logic run on the JVM; the migration and DAO queries run on SQLite. Not
checked: Room's and Compose's compilers, the iOS compile, lint, and how the screens look.

## 1. Data and domain

- [x] 1.1 `Tag`, tables, DAO, `MIGRATION_13_14`, golden SQL, repository, use cases, filter setting
- [x] 1.2 Tag filter in `GetTransactionWithFilterUseCase` and `GetDebtActivityUseCase`
- [x] 1.3 Tags column in the CSV and PDF report
- [x] 1.4a JVM tests green, 29 Dec (`assembleDebug lintDebug test`: 987 tests, 0 failures); Room's `14.json` matches `MIGRATION_13_14`
- [x] 1.4b Tests on the iOS simulator: `./gradlew :core:model:allTests :core:database:allTests :core:domain:allTests :core:data:allTests --continue > build-log.txt 2>&1` is green

## 2. Screens

- [x] 2.1 Form section and sheet; filter sheet and chips; list rows; search
- [x] 2.2 feature:tag, Settings row, route, Koin on Android and iOS
- [x] 2.3 Strings in 16 languages, 1.4.43 notes, CLAUDE.md
- [x] 2.4a `assembleDebug lintDebug test` green, 29 Dec
- [x] 2.4b After the keyboard fix in the tag sheet (Done with nothing typed closes the keyboard), and with the screenshots: `./gradlew assembleDebug lintDebug test spotlessCheck :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true --continue > build-log.txt 2>&1` is green

## 3. Final verification

Results, 29 Dec (from the logs): Android build, lint, spotless and screenshots green; 60 device tests on a Pixel 6a (database 53, data 7);
184 tests on the iOS simulator and the framework link. The phone test was confirmed by Naveen.

- [x] 3.1 With a phone connected: `./gradlew :core:database:connectedAndroidDeviceTest :core:data:connectedAndroidDeviceTest`
- [x] 3.2 iOS: `./gradlew :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 :feature:tag:compileKotlinIosSimulatorArm64`
- [x] 3.3 Phone test: update over the released version (data intact); add a transaction with a new and an existing tag; edit and remove a tag; discard prompt; filter by one and two tags on Transactions, Home and Analysis; delete the filtered tag (list comes back); rename; search "#name"; delete + undo keeps tags; repeat hint; CSV and PDF with and without tags; dark theme, large font, Arabic
- [x] 3.4 Archive
