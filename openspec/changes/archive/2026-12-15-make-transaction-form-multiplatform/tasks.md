# Tasks: make-transaction-form-multiplatform

## 1. Module to Kotlin Multiplatform, no code moved yet (D1, D9)

- [x] 1.1 Build file: KMP + Compose plugins; source-set dependencies as D9; `lintChecks(:lint-rules)` and the lint baseline kept (D10); catalog: `compose-mp-lifecycle-viewmodelSavedstate`
- [x] 1.2 Move `src/main` (code, `res`, the manifest with ML Kit's `<queries>` and model meta-data) to `src/androidMain` and the tests to `src/androidHostTest`, unchanged; baseline paths updated
- [x] 1.3 Verify: `./gradlew :feature:transaction:compileAndroidMain :feature:transaction:testAndroidHostTest assembleDebug lintDebug spotlessCheck --continue > build-log.txt 2>&1` is green; `./gradlew :feature:transaction:tasks --all >> build-log.txt 2>&1` shows the module's lint tasks; the debug app's merged manifest still has `ACTION_SCAN_DOCUMENT` and `com.google.mlkit.vision.DEPENDENCIES`

## 2. Strings to composeResources (D2, D3)

- [x] 2.0 Lint (D10): apply `com.android.lint`, register `lintDebug` → `lint`. Checked 15 Dec with a probe in `androidMain`: RawMaterialUsage reported, and the module's baseline applies; a probe in `commonMain` must be reported too
- [x] 2.1 Script-move the strings (16 languages; 116 + the untranslated range separator) to `commonMain/composeResources` with numbered arguments and plain apostrophes; copy core:common's two error strings; remove `res`. Checked against `HEAD`: 1,857 entries identical apart from those two rules
- [x] 2.2 Callers in the module, `HomeScreen`, `BudgetDetailScreen`, dashboard (`RecurringFrequency.label: StringResource`) use `Res`; the three events carry `StringResource`; snackbars use `getString`
- [x] 2.3 `TransactionStringsTest` (16 languages, 119 entries, escapes, arguments, plurals) and `TransactionStringsParityTest`
- [x] 2.4 Verify: `./gradlew :feature:transaction:lintDebug > build-log.txt 2>&1` FAILS with RawMaterialUsage in `LintProbeCommon.kt`; then, with the probe deleted, `./gradlew :feature:transaction:testAndroidHostTest :feature:dashboard:testDebugUnitTest :feature:budget:testDebugUnitTest assembleDebug lintDebug spotlessCheck --continue >> build-log.txt 2>&1` is green

## 3. The form and number pad to commonMain (D4, D5, D7)

- [x] 3.1 Number pad's JVM calls behind `expect` (`numberpad/DecimalText.kt`; Android `actual`s are the same calls); `plainDecimalText`; `PlainDecimalTextTest` (common) and `DecimalTextEquivalenceTest` (JVM vs BigDecimal)
- [x] 3.2 Move the form, number pad, quick picks, type selection, receipt chips and `SearchMatching` to `commonMain`; `Uuid`, epoch millis from `Clock`; core:designsystem `BackHandler`, core:settings display text; `ReceiptTextReader` interface common, `MlKitReceiptTextReader` Android; `rememberPlatformReceiptScanner` expect/actual; `rememberPlatformImagePicker`; `canAttach`; shared `TransactionCreateRoute` + Android `TransactionCreateScreen(shareRepository)` wrapper; previews to `androidMain` `*Previews.kt`
- [x] 3.3 `TransactionFormViewModelModule` (common); Android module includes it; `UuidFormatTest`
- [x] 3.4 Verify: `./gradlew :feature:transaction:allTests :feature:transaction:testAndroidHostTest assembleDebug :app:testDebugUnitTest --tests "*AndroidKoinGraphTest*" lintDebug spotlessCheck --continue > build-log.txt 2>&1` is green (15 Dec: 111 JVM and 3 iOS tests, Koin graph and lint green; the last run's only failure, a dangling KDoc in `DecimalText.kt`, is fixed and re-checked by 4.4's `spotlessCheck`)

## 4. iOS (D6, D8)

- [x] 4.1 core:data `iosMain` placeholders (`IosPlaceholderRepositories.kt`) in `IosRepositoryModule`; feature:transaction `TransactionFormIosModule` (a receipt reader that finds nothing); `IosKoinGraphTest` resolves `TransactionCreateViewModel` (with a `SavedStateHandle`), `NumberPadViewModel` and the seven new bindings
- [x] 4.2 `TransactionFormRenderTest` (feature:transaction `iosTest`): the form renders with scan and attachments, hides both when the platform has neither, and iOS's scanner and picker are null
- [x] 4.3 `:shared` applies Compose; `iosAppModules` (data + navigator + form); `SharedScreens.transactionForm(onClose)`; `iosApp` data tab "Add (shared form)" sheet (`SharedFormView.swift`) that reloads the list on close
- [x] 4.4 Verify: `./gradlew :feature:transaction:allTests :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 spotlessCheck --continue > build-log.txt 2>&1` is green; `cd iosApp && xcodegen && xcodebuild -project ExpenseManagerSmoke.xcodeproj -scheme ExpenseManagerSmoke -destination 'generic/platform=iOS Simulator' build >> ../build-log.txt 2>&1` succeeds

## 5. Docs

- [x] 5.1 CLAUDE.md: feature:transaction is KMP (what's common, what's Android), its `Res`, the iOS stand-ins, `:shared` hosts Compose
- [x] 5.2 Project doc `claude/kmp-transaction-form-plan.md`: 21 done, next steps

## 6. Final verification

- [x] 6.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 6.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; bundle within ±150 KB of 14,653,727 bytes (15 Dec: 14,781,964 bytes, +128,237)
- [x] 6.3 Phone test (release build): add an expense, income and transfer; edit and delete one; number pad; repeat; quick picks; scan a receipt; attach a photo; discard-changes sheet; back gesture; same-account transfer message; switch the app language and check the form's texts; recurring list and edit; transaction list and search; Home's upcoming card
- [x] 6.4 Simulator: smoke app → Add (shared form) → save an expense → it's in the list; back closes the form
- [x] 6.5 Archived by hand on 15 Dec (the OpenSpec CLI is not reachable from the agent shell): spec deltas merged into `openspec/specs`; run `openspec validate --specs --strict` on the Mac to double-check
