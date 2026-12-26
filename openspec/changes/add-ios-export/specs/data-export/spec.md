## ADDED Requirements

### Requirement: Export on iOS
On iOS the Export screen SHALL write the same CSV and PDF reports as Android (shared report and
layout) and let the user save them to Files or share them.

#### Scenario: Same CSV on both platforms
- **WHEN** `CsvWriterTest` runs on the JVM and the iOS simulator with the export test data
- **THEN** the CSV text is identical

#### Scenario: Export resolves on iOS
- **WHEN** `IosKoinGraphTest` runs
- **THEN** `ExportFileUseCase` resolves (not listed in `USE_CASES_NOT_ON_IOS_YET`)
