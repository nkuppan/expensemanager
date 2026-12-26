# Tasks: add-ios-share-and-links

## 1. Shared links
- [x] 1.1 `AppLinks` in core:data commonMain; Android `ShareRepositoryImpl` uses it (same URLs)
- [x] 1.2 Verify: `./gradlew spotlessApply :core:data:testAndroidHostTest assembleDebug > build-log.txt 2>&1`

## 2. iOS share repository
- [x] 2.1 `IosShareRepository` (share, email, print, links, rate, review, settings)
- [x] 2.2 `IosComponentProvider` uses it; `IosAppInstallInfo.canAskForReview = true`; form review on iOS
- [x] 2.3 Verify: `./gradlew :core:data:compileKotlinIosSimulatorArm64 :shared:iosSimulatorArm64Test :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1`

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green
- [ ] 3.2 Phone: Rate, About links, share unchanged
- [ ] 3.3 Simulator: About links open Safari, Share app shows the sheet, "Open settings" opens Settings
- [ ] 3.4 `openspec validate add-ios-share-and-links --strict`; archive
