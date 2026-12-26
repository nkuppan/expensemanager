## ADDED Requirements

### Requirement: Receipt scanning on iOS
On iOS the transaction form SHALL offer receipt scanning with the document camera and Vision text
recognition, and fill the form through the shared receipt parser.

#### Scenario: Recorded Vision text parses
- **WHEN** the iOS reader test feeds recorded Vision results of the sample receipts
- **THEN** the parser returns the same amount, date and merchant as the Android samples
