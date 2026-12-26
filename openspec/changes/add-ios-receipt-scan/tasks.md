# Tasks: add-ios-receipt-scan

## 1. Reader
- [x] 1.1 `VisionReceiptTextReader` (Vision lines in pixels through the shared `ReceiptRows`); `VisionReceiptTextReaderTest` reads a drawn receipt with its total on one row
- [x] 1.2 Verify: `./gradlew :feature:transaction:iosSimulatorArm64Test > build-log.txt 2>&1`

## 2. Scanner
- [x] 2.1 iOS `rememberPlatformReceiptScanner` (document camera); form shows Scan on iOS
- [x] 2.2 Verify: `./gradlew spotlessApply :feature:transaction:lintDebug assembleDebug :shared:linkDebugFrameworkIosSimulatorArm64 > build-log.txt 2>&1`

## 3. Final verification
- [ ] 3.1 `./gradlew spotlessApply test lintDebug assembleDebug :shared:iosSimulatorArm64Test > build-log.txt 2>&1` green
- [ ] 3.2 Phone: scanning unchanged
- [ ] 3.3 iPhone (device; the simulator has no camera): scan two receipts, amount/date/merchant filled
- [ ] 3.4 `openspec validate add-ios-receipt-scan --strict`; archive
