# Tasks: add-ios-export

## 1. Shared screen
- [x] 1.1 Export screen and components to commonMain; destination picker `expect`/`actual` (Android unchanged)
- [x] 1.2 Verify: `./gradlew spotlessApply :feature:export:lintDebug :feature:export:testAndroidHostTest :core:data:testAndroidHostTest assembleDebug > build-log.txt 2>&1`

## 2. iOS export
- [x] 2.1 `IosExportTextSource` (labels copied, `ExportLabelsParityTest`), `IosExportRepository`; share sheet; route shared; Koin + must-resolve list
- [x] 2.2 Verify: `./gradlew :core:data:iosSimulatorArm64Test :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1`

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug bundleRelease :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green (CSV/PDF legacy-equivalence tests included)
- [ ] 3.2 Phone: CSV and PDF export unchanged
- [ ] 3.3 Simulator: export CSV and PDF, save to Files, open them; share sheet works
- [ ] 3.4 `openspec validate add-ios-export --strict`; archive
