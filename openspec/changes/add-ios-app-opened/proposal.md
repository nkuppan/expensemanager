# Proposal: add-ios-app-opened

## Why
Follow-up of add-ios-firebase: iOS sends analytics now but no `app_opened`, so opens, their
sources and retention can't be compared across the two platforms.

## What changes
- The rule that decides which visits are an open, and with which source, moves from Android's
  `MainViewModel` to `AppOpenTracker` (`:appshell` commonMain, with tests), as `AppLockState` did.
  `MainViewModel` delegates to it; Android's behaviour and `MainViewModelTest` are unchanged.
- iOS: `IosAppOpenTracker` (`:shared`) reports `app_opened`: `launcher` at launch, the
  notification's source for a tapped notification (the same values as Android), `resume` after
  30 s or more in the background. Becoming active without leaving (the Face ID sheet, Control
  Center) is not an open.

## User-visible impact
None.

## Not in this change
User properties on iOS (Android's `UserPropertiesTracker` is still in `:app`).

## Impact
appshell (`AppOpenTracker`), app (`MainViewModel`, `AppOpenSource`), shared.

## Rollback
Revert; no stored data.
