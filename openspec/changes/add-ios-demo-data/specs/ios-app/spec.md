## ADDED Requirements

### Requirement: Demo data in iOS debug builds
iOS Debug builds SHALL offer Settings → Developer → "Load demo data" with the same generator and
seeder as Android's debug builds, in the app's currency and language. App Store (Release) builds
SHALL NOT offer it.

#### Scenario: Debug build
- **WHEN** Load demo data is tapped in an iOS Debug build
- **THEN** the app is filled with the sample accounts, transactions, budgets, debts and planned entries

#### Scenario: Release build
- **WHEN** Settings is opened in an iOS Release build
- **THEN** there is no Developer section
