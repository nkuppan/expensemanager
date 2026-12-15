# Delta: ios-app

## ADDED Requirements

### Requirement: The smoke app opens the shared transaction form
The iOS smoke app SHALL present the shared transaction form from its data tab through a Swift
entry point that takes only a close callback; saving SHALL add a real transaction and close the
form.

#### Scenario: Save from the shared form
- **WHEN** the smoke app is built with `xcodebuild` and, on the simulator, an expense is saved from "Add (shared form)"
- **THEN** the form closes and the data tab lists the new expense
