# Proposal: make-export-multiplatform

## Why

Change 11 split core:data and left export in `androidMain`; this is the third and last part of
that split (decision 29 Nov). The iOS app needs the same CSV and PDF exports, and today all of it
is Android code:
- `CsvExportStrategy` writes with opencsv (a Java library);
- `PdfExportStrategy` draws with `android.graphics.pdf.PdfDocument`, `Canvas` and `Paint`;
- both read their labels with `context.getString`, format dates with core:common's
  `java.text` helpers and amounts with `String.format(Locale.getDefault(), "%.2f")`;
- `BaseExportStrategy` builds the file name from `System.currentTimeMillis()` and writes to a
  picked content URI or the cache `exports` folder.

CSV and PDF also build the same summary and the same 10-column table twice, once per format.
Nothing pins either output, so a rewrite could change what users get without a test noticing.

Decisions 30 Nov:
- one shared report model that both formats render, with labels, dates and amounts supplied by
  the platform;
- the PDF layout (page size, columns, page breaks, clipping) shared, and each platform only
  draws it: Android's `Canvas`, iOS CoreGraphics and CoreText;
- a pure Kotlin CSV writer whose output is byte-identical to opencsv's, then opencsv removed;
- amounts keep today's format (the device language's decimal separator); revisiting that is a
  separate change.

## What Changes

- **Pinning first.** Today's `BaseExportStrategy`, `CsvExportStrategy` and `PdfExportStrategy`
  are copied into `src/legacyExport/kotlin` as `Legacy…`, the same pattern as change 12's
  `legacyBackup`. The only edit is an injected `Clock` instead of `Clock.System`, so old and new
  output can be compared at the same instant. They're compiled into `androidHostTest` and
  `androidDeviceTest` only; opencsv stays as a test dependency for them.
- **Shared export in `core:data` `commonMain` (`repository/export/`):**
  - `ExportText`: the platform's labels (an `ExportLabel` enum), date, time and amount
    formatting, enum display names and category names.
  - `ExportReport` and `ExportReportBuilder`: the title, the summary rows (exported on, total
    transactions, income, expense, net balance), the 10 column headers and one row per
    transaction with the signed amount.
  - `CsvWriter`: quotes every field, doubles quotes, `\n` line ends, UTF-8 without BOM, and the
    formula guard (`toCsvSafeText`) on the free-text columns, as today.
  - `PdfLayout`: A4 landscape, the same margins, column widths, row heights, colours and
    font sizes as today; page breaks with the header repeated; text clipped with "…". It
    produces drawing operations (text, rectangle, line) per page, measured through a platform
    `PdfTextMeasurer`.
  - The export file name (`expense_manager_<millis>.csv|pdf`) from a `Clock`.
- **Android (`androidMain`):** `AndroidExportText` (`R.string`, core:common's date helpers,
  today's amount format); `AndroidPdfRenderer` draws the operations with `PdfDocument`; the two
  strategies use the shared pieces. `ExportRepository` and file handling (picked URI, cache
  folder, FileProvider path) are unchanged. opencsv leaves the app.
- **iOS (`iosMain`):** `IosPdfRenderer` and a CoreText measurer, writing a PDF into memory with
  `CGPDFContext`. The iOS `ExportText`, export screen, file picker and share sheet come in
  Phase 3 and 4.
- **Tests:**
  - `commonTest` (JVM and simulator): `CsvWriterTest`, `ExportReportBuilderTest`,
    `PdfLayoutTest` with a fake measurer.
  - `androidHostTest`: `CsvLegacyEquivalenceTest`, the old and new CSV byte for byte under
    several locales and tricky text.
  - `androidDeviceTest`: `PdfLegacyEquivalenceTest`, the old and new PDF rendered to bitmaps
    with `PdfRenderer` and compared pixel by pixel.
  - `iosTest`: `IosPdfRendererTest`, a valid PDF with the page count the layout predicts.
- **Docs:** CLAUDE.md (export section) and the roadmap.

**User-visible impact:** none. CSV files are byte-identical and PDFs render identically on
Android.

## Capabilities

### New Capabilities
- `data-export`: what a CSV and a PDF export contain, how they're laid out, and which parts
  each platform supplies.

### Modified Capabilities
None.

## Impact

- **core/data:**
  - `commonMain/…/repository/export/` (new shared code);
  - `androidMain` (`BaseExportStrategy`, `CsvExportStrategy`, `PdfExportStrategy`, new
    `AndroidExportText` and `AndroidPdfRenderer`, `KoinRepositoryModule` if the constructors
    change);
  - `iosMain` (`IosPdfRenderer`, the CoreText measurer);
  - tests in `commonTest`, `androidHostTest`, `androidDeviceTest`, `iosTest`; the existing
    `CsvSafeTextTest` moves to `commonTest`;
  - `src/legacyExport/kotlin` (new, test-only);
  - `build.gradle.kts` (opencsv from main to test dependencies, the legacy source directory).
- **gradle/libs.versions.toml:** no new entries; opencsv stays for tests.
- **Docs:** CLAUDE.md and the roadmap.
- **Not in scope:**
  - the iOS `ExportText` (needs the shared strings from Phase 3), the iOS export screen, file
    saving and sharing (Phase 4);
  - any change to the amount format or the columns;
  - `ExportRepository`'s interface and `ExportFileUseCase`.

**Rollback:** revert the change's commits on `feature/kmp-migration`. Exports are produced on
demand and nothing is stored, so there is nothing to migrate back.
