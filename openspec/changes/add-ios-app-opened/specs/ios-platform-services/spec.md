## ADDED Requirements

### Requirement: app_opened on iOS follows Android's rule
iOS SHALL report `app_opened` with a `source` under the same rule as Android, from one shared
`AppOpenTracker`: the launch is `launcher`, a tapped notification reports its own source, coming
back after 30 seconds or more in the background is `resume`, and a shorter trip away or becoming
active without going to the background is not an open.

#### Scenario: Shared rule
- **WHEN** `AppOpenTrackerTest` runs on the JVM and the iOS simulator
- **THEN** a launch is reported once, a return after 30 s is `resume`, a return within 30 s is
  not reported, and a notification tap in the background reports the notification's source

#### Scenario: Android unchanged
- **WHEN** `MainViewModelTest` runs
- **THEN** its app_opened tests pass without changes
