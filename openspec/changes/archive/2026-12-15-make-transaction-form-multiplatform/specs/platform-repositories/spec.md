# Delta: platform-repositories

## ADDED Requirements

### Requirement: iOS placeholders for Android-only services
Until Phase 4, iOS SHALL bind analytics, feedback, budget alerts, shared receipts and image
storage to placeholders that send nothing, ask for nothing and store nothing on disk, so shared
ViewModels resolve.

#### Scenario: The form's ViewModel resolves on iOS
- **WHEN** `IosKoinGraphTest` runs on the iOS simulator
- **THEN** `TransactionCreateViewModel` resolves
