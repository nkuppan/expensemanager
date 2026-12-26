## ADDED Requirements

### Requirement: User properties on iOS are Android's
iOS SHALL set the same analytics user properties as Android, from one shared
`UserPropertiesTracker`: the same names, buckets and choices, never money or free text. Only the
notification permission, a placed widget and the app's language come from the platform;
`widget_placed` SHALL NOT be set on iOS, which has no widget.

#### Scenario: Shared buckets
- **WHEN** `UserPropertiesBucketsCommonTest` runs on the JVM and the iOS simulator
- **THEN** transactions, accounts and theme names use Android's buckets and names

#### Scenario: Android unchanged
- **WHEN** `UserPropertiesBucketsTest` runs
- **THEN** it passes against AppCompatDelegate's night modes without changes to its checks
