# Proposal: add-ios-app-lock

## Why
Parity plan step 5. Android locks the app with biometrics (setting `app_lock_enabled`, gating in
`MainActivity`) and can block screenshots; on iOS the setting does nothing.

## What changes
- The lock gate moves into the shared shell: `App()` shows a lock screen while locked, unlocks
  through an `expect` authenticator, and locks again after the app has been in the background
  (same timeout rule as Android, moved to shared code).
- Android authenticator: today's `BiometricPrompt` code, unchanged behaviour.
- iOS authenticator: `LAContext.evaluatePolicy(.deviceOwnerAuthentication)` (Face ID / Touch ID,
  passcode fallback); `NSFaceIDUsageDescription`.
- Screenshot setting on iOS: iOS can't block screenshots, so the setting becomes "hide content in
  the app switcher" (a blur over the window while inactive); the row's text says so on iOS.

## User-visible impact
iOS: Face ID app lock; app-switcher privacy. Android: none.

## Not in this change
A custom PIN.

## Impact
appshell (lock gate, lock screen), app (Android authenticator, `MainActivity` gating removed),
feature:settings (iOS row text), iosApp (Info.plist), shared.

## Rollback
Revert; the setting value is unchanged in storage.
