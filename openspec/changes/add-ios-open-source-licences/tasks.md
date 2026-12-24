# Tasks: add-ios-open-source-licences

- [x] 1 Catalog and plugin; `IosLicensesRepository`, `AboutIosModule`; placeholder JSON
- [x] 2 Export: `./gradlew :shared:exportLibraryDefinitions` (unfiltered, 142 libraries, decided 23 Dec: no iOS-only variant is found, so a few Android-only libraries are listed too)
- [x] 3 Verify: `./gradlew spotlessApply :feature:about:compileKotlinIosSimulatorArm64 :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 assembleDebug --continue >> build-log.txt 2>&1`
- [ ] 4 Simulator: About → Open-source licences lists the iOS libraries; a detail shows its text or link. Phone: Android list unchanged
