# ios-platform-services Specification

## Purpose

The iOS implementations of the services Android provides with Play, Firebase and its own APIs:
sharing and links, the app lock and Firebase (analytics without money data, Crashlytics and Remote
Config). Each sits behind the same interface as on Android, so the shared screens and use cases
work the same on both platforms.

## Requirements

### Requirement: iOS sharing and links
On iOS, `ShareRepository` SHALL share files through the system share sheet, open the app's web
links, the App Store page and the app's Settings page, and ask for an App Store review through
`SKStoreReviewController` under the same rule as Android.

#### Scenario: Links resolve to the same URLs
- **WHEN** `AppLinksTest` runs on the JVM and the iOS simulator
- **THEN** every link equals the URL Android opened before

#### Scenario: Share sheet on the simulator
- **WHEN** "Share app" is tapped in the iOS smoke app
- **THEN** the system share sheet appears with the pitch text

### Requirement: The review prompt follows the shared rule
The review prompt SHALL be requested only when `FeedbackRepository.shouldShowFeedbackDialog()` is
true, on both platforms.

#### Scenario: Not after a crash
- **WHEN** the previous run crashed
- **THEN** `shouldShowFeedbackDialog()` is false (covered by `FeedbackRepositoryImplTest`)

### Requirement: App lock on both platforms
When app lock is on, the shared shell SHALL require device authentication (Android biometrics or
device credential; iOS Face ID/Touch ID or passcode) at launch and after the app was in the
background longer than the shared timeout.

#### Scenario: Timeout rule
- **WHEN** `AppLockRulesTest` runs on the JVM and the iOS simulator
- **THEN** the app locks after the timeout and not before

### Requirement: iOS analytics follow the money-privacy rule
On iOS analytics events SHALL go to Firebase only after the shared `AnalyticsPrivacy` filter, so
no parameter or user property about money is sent.

#### Scenario: Money parameter dropped
- **WHEN** the iOS analytics test logs an event with an `amount` parameter through a fake bridge
- **THEN** the bridge receives the event without that parameter
