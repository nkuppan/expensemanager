# Proposal: add-ios-share-and-links

## Why
Parity plan step 5 (roadmap, 21 Dec; decided 25 Dec: one change per service). On iOS every
`ShareRepository` call does nothing (`IosComponentProvider`): sharing a file, rating, links to the
privacy policy, terms, GitHub and social pages, and the system settings. Export and backup (the
next changes) need the share sheet.

## What changes
- `IosShareRepository` (iosMain) implements `ShareRepository`:
  - `share(path)` / `sendEmail(path)`: `UIActivityViewController` with the file (Mail is one of
    its targets; no separate mail composer).
  - `print(path)`: `UIPrintInteractionController` with the file (PDF exports).
  - `openPrivacy/Terms/AboutUs/Github/Instagram/Twitter`: the same URLs as Android, opened with
    `UIApplication.openURL`.
  - `openRateUs()`: the App Store page (`itms-apps://apps.apple.com/app/id<APP_STORE_ID>`; the id
    is a constant set when the listing exists, change add-ios-app); until then the Play page.
  - `requestInAppReview()`: `SKStoreReviewController.requestReviewInScene` (iOS decides whether
    to show it; Apple limits it to three times a year).
  - `openAppSettings()`: `UIApplicationOpenSettingsURLString`.
- `IosComponentProvider` returns it; the transaction form's review request on iOS calls it (the
  Android rule for when to ask stays shared in `FeedbackRepository.shouldShowFeedbackDialog`, now
  allowed on iOS: `AppInstallInfo.canAskForReview = true`).
- The URLs move from core:data androidMain to a shared constant (`AppLinks`), used by both.

## User-visible impact
iOS: Share, Rate, the About links and "Open settings" work. Android: none.

## Not in this change
Export screen (add-ios-export), backups (add-ios-backup-and-restore), the store id (add-ios-app).

## Impact
core:repository (none), core:data (`AppLinks` commonMain, iOS share repository, `IosAppInstallInfo`),
appshell (`IosComponentProvider`), feature:transaction (iOS review call), shared (Koin).

## Rollback
Revert this change's commits on main; no stored data changes.
