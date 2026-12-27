# Proposal: add-ios-onboarding

## Why
Found in the iOS release check (26 Dec): the iOS app always opens on Home, so a new user never
sees onboarding (currency, accounts, reminder). Android opens on onboarding until it is finished.

## What changes
- `SharedScreens.app()` reads `GetOnboardingStatusUseCase` once per launch, as Android's
  `MainViewModel`, and opens on `Onboarding` until it is finished, then on Home. Nothing is drawn
  until the status is known. The shared onboarding flow already moves to Home when done.
- As on Android, the app lock and a tapped reminder's add form apply only after onboarding.

## User-visible impact
iOS: a fresh install starts with onboarding. Android: none.

## Impact
shared (`SharedScreens`).

## Rollback
Revert; the onboarding flag is the same setting Android uses.
