## ADDED Requirements

### Requirement: iOS analytics follow the money-privacy rule
On iOS analytics events SHALL go to Firebase only after the shared `AnalyticsPrivacy` filter, so
no parameter or user property about money is sent.

#### Scenario: Money parameter dropped
- **WHEN** the iOS analytics test logs an event with an `amount` parameter through a fake bridge
- **THEN** the bridge receives the event without that parameter
