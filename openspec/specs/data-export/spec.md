# data-export Specification

## Purpose

What a CSV and a PDF export contain and how they're laid out: one report built in shared Kotlin from the transactions and the platform's texts, written as CSV byte-identical to the previous opencsv output, and laid out as PDF pages in shared code that each platform only draws (Android PdfDocument, iOS CoreGraphics/CoreText).

## Requirements

### Requirement: Export content
An export SHALL contain a summary (exported on, total transactions, total income, total expense,
net balance) and one row per transaction with ten columns: date, time, transaction type,
category, category type, from account, account type, to account, amount (negative for expenses)
and notes. The content SHALL be built once in shared code for both CSV and PDF.

#### Scenario: Report built from transactions
- **WHEN** `ExportReportBuilderTest` builds a report with a fake `ExportText` from an income, an expense and a transfer
- **THEN** the summary has the five rows with income, expense and income − expense, the table has the ten column labels, and the expense row's amount sign is negative, on the Android host and the iOS simulator

#### Scenario: Empty export
- **WHEN** a report is built from no transactions
- **THEN** it has the summary with zero totals and the column headers, and no rows

### Requirement: The platform supplies the text
Labels, dates, times, amounts, enum names and category names SHALL come from the platform's
`ExportText`; on Android they SHALL be the same strings and formats as before this change.

#### Scenario: Android text matches the previous exporter
- **WHEN** `CsvLegacyEquivalenceTest` compares the legacy and new CSV under several locales
- **THEN** every label, date, time, amount and category name is identical

### Requirement: CSV output is stable
A CSV export SHALL quote every field, double any `"` inside a field, separate fields with `,`,
end every row (including the empty row between summary and table) with `\n`, and be UTF-8
without a byte order mark. Category, account names and notes SHALL be prefixed with `'` when they
start with `=`, `+`, `-`, `@`, a tab or a carriage return. The bytes SHALL be identical to the
output of the previous opencsv-based exporter for the same data, locale and time.

#### Scenario: Same bytes as the previous exporter
- **WHEN** `CsvLegacyEquivalenceTest` exports the same transactions with the legacy and the new CSV strategy at the same fixed time, under the `en`, `de`, `ar`, `hi` and `ja` locales, including quotes, commas, newlines, formula prefixes, emoji and an empty list
- **THEN** both files have identical bytes

#### Scenario: Quoting rules
- **WHEN** `CsvWriterTest` encodes fields containing `"`, `,`, a newline and an empty string
- **THEN** each field is quoted, inner quotes are doubled, and rows end with `\n`, on the Android host and the iOS simulator

#### Scenario: Formula-like text is neutralised
- **WHEN** a note is `=HYPERLINK("http://x")` or an account name is `-2`
- **THEN** the CSV cell is `'=HYPERLINK(""http://x"")` or `'-2`

### Requirement: PDF layout is shared
A PDF export SHALL be laid out by shared code (`PdfLayout`) on A4 landscape pages (842 × 595 pt)
with the title and summary on the first page, the column header on every page, alternate rows
shaded starting again on each page, and text that doesn't fit its column clipped with "…" as
measured by the platform. Platforms SHALL only draw the layout's text, rectangles and lines.

#### Scenario: Page breaks and repeated headers
- **WHEN** `PdfLayoutTest` lays out 200 transactions with a fake measurer
- **THEN** every page starts with the column header, no row crosses the bottom margin, the first row of each page is unshaded, and the page count matches the rows that fit

#### Scenario: Clipping
- **WHEN** a cell's text is wider than its column
- **THEN** the layout draws the longest prefix that fits followed by "…"

### Requirement: Android PDF is unchanged
On Android the PDF SHALL render identically to the previous `PdfDocument`-based exporter for the
same data, locale and time.

#### Scenario: Same pixels as the previous exporter
- **WHEN** `PdfLegacyEquivalenceTest` runs on an Android device for 0, 1, 30 and 200 transactions (with clipped and non-Latin text) and renders every page of both PDFs with `PdfRenderer`
- **THEN** both have the same page count and every page's pixels are equal

### Requirement: iOS renders the PDF
On iOS the shared layout SHALL render to PDF bytes with CoreGraphics and CoreText, without UIKit.

#### Scenario: Valid PDF with the predicted pages
- **WHEN** `IosPdfRendererTest` renders a 200-transaction report on the iOS simulator, with accented, Arabic and Devanagari text
- **THEN** the bytes start with `%PDF` and the document's page count equals the number of pages `PdfLayout` produced

### Requirement: Export on iOS
On iOS the Export screen SHALL write the same CSV and PDF reports as Android (shared report and
layout) and let the user save them to Files or share them.

#### Scenario: Same CSV on both platforms
- **WHEN** `CsvWriterTest` runs on the JVM and the iOS simulator with the export test data
- **THEN** the CSV text is identical

#### Scenario: Export resolves on iOS
- **WHEN** `IosKoinGraphTest` runs
- **THEN** `ExportFileUseCase` resolves (not listed in `USE_CASES_NOT_ON_IOS_YET`)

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
