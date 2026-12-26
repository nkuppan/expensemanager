## ADDED Requirements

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
