## ADDED Requirements

### Requirement: App lock on both platforms
When app lock is on, the shared shell SHALL require device authentication (Android biometrics or
device credential; iOS Face ID/Touch ID or passcode) at launch and after the app was in the
background longer than the shared timeout.

#### Scenario: Timeout rule
- **WHEN** `AppLockRulesTest` runs on the JVM and the iOS simulator
- **THEN** the app locks after the timeout and not before
