# Tasks: move-transaction-form-scan-and-quick-picks

## 1. The form

- [x] 1.1 Top bar: scan icon (spinner while reading) when `canScanReceipt`; chip removed from the details card
- [x] 1.2 Quick picks above the type switch; "Transaction Type" and "Details" sections back
- [x] 1.3 `TransactionFormRenderTest`: scan found by content description
- [x] 1.4 Verify: `./gradlew :feature:transaction:allTests :feature:transaction:testAndroidHostTest assembleDebug lintDebug spotlessCheck --continue > build-log.txt 2>&1` is green (15 Dec: 6 iOS and 111 JVM tests, lint and spotless green)

## 2. Final verification

- [x] 2.1 Phone test (confirmed 15 Dec): new expense shows Frequent chips at the top, the scan icon in the top bar (spinner while reading, then the amount fills in), both headers; editing shows the delete icon and no scan icon; the number pad still offers scan and quick picks
- [x] 2.2 Board updated 15 Dec; archived by hand (spec delta merged into `openspec/specs/shared-transaction-form`)
