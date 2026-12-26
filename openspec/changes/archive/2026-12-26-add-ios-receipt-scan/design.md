# Design: add-ios-receipt-scan

## Decisions
### D1. VisionKit document camera + Vision OCR
Built in, on-device, no extra SDK. *Alternatives:* ML Kit for iOS — lost: adds a CocoaPods/SPM
dependency and size; Live Text (`ImageAnalyzer`) — lost: iOS 16 API is UI-bound.

### D2. Reading order
Vision's lines go, converted to pixels with a top-left origin, through the shared `ReceiptRows`
(core:domain), the same row rebuilding Android applies to ML Kit's lines, so the parser sees the
same rows. A test draws a two-column receipt and checks the total and its amount share a row.
The form hides "Scan" where `VNDocumentCameraViewController.isSupported()` is false. The simulator
reports true (its camera shows nothing), and Vision text recognition may not run there; the reader
test skips its check when Vision returns nothing, and scanning is checked on an iPhone (task 3.3).

## Risks
- Different OCR wording than ML Kit → the parser's tests run on recorded iOS text samples (amount,
  date, merchant).
- No camera on the simulator → test with `VNRecognizeTextRequest` on bundled receipt images.

## Migration and rollback
No data; revert.
