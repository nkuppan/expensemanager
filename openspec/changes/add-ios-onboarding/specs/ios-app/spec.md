## ADDED Requirements

### Requirement: iOS starts with onboarding until it is finished
On launch the iOS app SHALL open on the onboarding flow while onboarding isn't finished, and on
Home after, reading the same setting as Android once per launch. The app lock and a tapped
reminder's add form SHALL apply only after onboarding, as on Android.

#### Scenario: Fresh install
- **WHEN** the app is installed fresh and opened on the simulator
- **THEN** onboarding opens, and finishing it lands on Home

#### Scenario: Returning user
- **WHEN** onboarding was finished before and the app is opened again
- **THEN** it opens on Home
