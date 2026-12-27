# Proposal: add-ios-release-fixes

## Why
The iOS release check (26–27 Dec) found what an App Store build must not ship with, and two
gaps against Android.

## What changes
- **No Google Play link on iOS:** the share-the-app text (Home and Settings) carries the app's
  website instead of the Play Store, and "Rate us" opens the App Store review page when
  `APP_STORE_ID` is set, else the website. App Review rejects apps that point to another store.
- **No Android release notes on iOS:** the notification centre lists `WHATS_NEW_RELEASES` only
  where `showsReleaseNotes` (Android); the bell's dot ignores them on iOS. iOS gets its own notes
  later.
- **Search by the names shown:** `IosCategoryDisplayNames` gives search the built-in category names
  in the app's language (Compose resources), as Android's `LocalizedCategoryDisplayNames`.
- **Firebase `app_open`:** `trackAppOpenEvent()` once per launch, as Android's `MainViewModel`.
- **Home scroll:** the Compose view is pinned to the screen in SwiftUI; sized to its content, Home's
  list sprang back.
- Stale "not available yet" comments removed.

## User-visible impact
iOS: share and rate links go to the website / App Store; no Android notes in the bell; search finds
translated category names; Home scrolls. Android: none.

## Impact
feature:dashboard, feature:settings, feature:transaction, core:data (iOS share), shared, iosApp.

## Rollback
Revert; no stored data.
