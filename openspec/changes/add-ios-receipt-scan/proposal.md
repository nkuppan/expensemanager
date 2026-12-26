# Proposal: add-ios-receipt-scan

## Why
Parity plan step 5. The receipt parser is shared (`ReceiptReader`), but scanning uses ML Kit on
Android; on iOS `rememberPlatformReceiptScanner` is null and the form hides "Scan".

## What changes
- iOS `rememberPlatformReceiptScanner`: `VNDocumentCameraViewController` (scan a receipt) and
  Vision's `VNRecognizeTextRequest` (accurate, language correction on) to get the text, then the
  shared parser fills the form exactly as on Android.
- iOS `ReceiptTextReader` returns lines in reading order (top to bottom, left to right), as ML Kit's
  blocks are fed today.
- Camera permission text (shared with add-ios-photos).

## User-visible impact
iOS: "Scan receipt" in the form. Android: none.

## Not in this change
Receipts shared from other apps (share extension); scanning an existing photo.

## Impact
feature:transaction (iOS scanner and reader actuals), iosApp (Info.plist), shared.

## Rollback
Revert; no data.
