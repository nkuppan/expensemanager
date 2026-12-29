# Delta: data-export

## ADDED Requirements

### Requirement: Tags column
When at least one exported transaction has a tag, the report SHALL have an eleventh, last column with
each transaction's tag names separated by ", ". Otherwise the export SHALL be identical to one made
before tags existed.

#### Scenario: Only with tags
- **WHEN** `ExportReportBuilderTest` builds a report from an untagged and a tagged transaction
- **THEN** the report has eleven columns and the untagged row's last cell is empty

#### Scenario: Without tags
- **WHEN** `CsvLegacyEquivalenceTest` and `PdfLegacyEquivalenceTest` run
- **THEN** the CSV bytes and PDF pixels equal the previous exporters'
