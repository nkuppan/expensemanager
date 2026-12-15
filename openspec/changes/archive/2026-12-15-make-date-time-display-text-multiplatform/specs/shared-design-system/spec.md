## ADDED Requirements

### Requirement: Transaction rows are shared
`TransactionItem` SHALL be in core:designsystem's `commonMain`, showing the row's day in the
user's date format through core:settings and resolving stored colours with Android's
`getColorValue` rules (empty or unparseable → black).

#### Scenario: iOS builds
- **WHEN** `./gradlew :core:designsystem:compileKotlinIosArm64 :core:designsystem:compileKotlinIosSimulatorArm64` runs
- **THEN** it succeeds

#### Scenario: Colours resolve as before
- **WHEN** `SharedHelpersEquivalenceTest` compares `parseColorIntOr` with `getColorValue` for empty, null, valid, named and invalid colours
- **THEN** every result is identical
