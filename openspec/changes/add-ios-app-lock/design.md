# Design: add-ios-app-lock

## Decisions
### D1. Gate in the shared shell
One gate for both platforms in `App()`. *Alternative:* keep Android's in `MainActivity` and add a
Swift one — lost: two copies of the timeout rule.

Implementation: the shared pieces are `AppLockState` (unlock state and the 30 s re-lock rule) and
`AppLockGate` (the lock screen drawn over the content) in `:appshell`. Android's `MainActivity`
wraps `MainScreen` in the gate (MainScreen hosts `App()`), and iOS wraps `App()` in `SharedScreens`;
each platform drives the state from its own lifecycle and runs its own prompt.

### D2. Passcode fallback
`.deviceOwnerAuthentication` (biometrics, then passcode), matching Android's `DEVICE_CREDENTIAL`
fallback. *Alternative:* biometrics only — lost: locks out users without Face ID set up.

### D3. Screenshot setting on iOS
Blur in the app switcher. *Alternative:* hide the row on iOS — lost: the privacy need is the same.

## Risks
- Android behaviour drift while moving the gate → keep the Android authenticator code as is and
  test the timeout rule in commonTest; phone check of lock after background.
- Face ID prompt during onboarding → the gate only applies when the setting is on.

## Migration and rollback
Setting key and type unchanged; revert.
