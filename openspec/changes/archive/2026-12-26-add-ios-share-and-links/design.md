# Design: add-ios-share-and-links

## Decisions
### D1. One share sheet for share and email
`UIActivityViewController` offers Mail, Messages, Files and AirDrop. *Alternative:*
`MFMailComposeViewController` for `sendEmail` — lost: needs a mail account set up, and the share
sheet already has Mail.

### D2. Presenting from Kotlin
The repository finds the top view controller of the key window (as `rememberShareApp` does) and
presents on the main queue. *Alternative:* a Swift delegate passed in — lost: more surface for no
gain while the app is one Compose `UIViewController`.

### D3. Review prompt
`SKStoreReviewController.requestReviewInScene(windowScene)` behind the existing shared rule.
*Alternative:* always open the App Store write-review page — lost: Apple's guidelines prefer the
system prompt.

### D4. Links shared
`AppLinks` (commonMain) holds the URLs; Android's `ShareRepositoryImpl` reads them too (same
values). *Alternative:* duplicate on iOS — lost: two copies drift.

## Risks
- Presenting while another sheet is up fails silently → present from the top-most presented
  controller.
- iPad popover anchor → not needed: the app is iPhone only (an iPad build would need
  `popoverPresentationController.sourceView`).

## Migration and rollback
No data. Revert restores the no-op provider.
