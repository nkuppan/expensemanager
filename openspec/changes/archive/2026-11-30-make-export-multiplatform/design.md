# Design: make-export-multiplatform

## Context

- **Callers:** `ExportFileUseCase` (core:domain, shared) loads the transactions and calls
  `ExportRepository.createCsvFile(uri, transactions)` or `createPdfFile(...)`, which return
  `Resource<ExportData>` (the picked URI, or the path of a file in the cache `exports` folder
  that the FileProvider shares).
- **Content, the same for both formats:**
  - summary: exported on (`date time` of now), total transactions, total income, total expense,
    net balance (income − expense);
  - table: date, time, transaction type, category (localized name for built-in categories),
    category type, from account, account type, to account, amount (negative for expenses),
    notes.
- **CSV today:** opencsv 5.12 `CSVWriter(output.writer())` with its defaults: `,` separator,
  every field quoted, `"` escaped as `""`, `\n` line end, UTF-8 (Kotlin's `writer()`), no BOM.
  A blank line (an empty row) separates summary and table. Category, account names and notes
  go through `toCsvSafeText()` (a leading `'` before `= + - @ \t \r`).
- **PDF today:** A4 landscape (842 × 595 pt), 32 pt margins, fixed column widths with notes
  taking the rest, title 16 pt bold, summary 9 pt, header row 22 pt on dark grey with white 8 pt
  bold text, rows 18 pt with every other row shaded, amounts green or red, a divider under each
  row, header repeated on every page, text clipped with "…" by `Paint.measureText`.
- **Formatting:** dates and times through core:common (`java.text`, `Locale.getDefault()`),
  enum names through `toCapitalize()`, amounts with `String.format(Locale.getDefault(), "%.2f")`.

## Goals / Non-Goals

**Goals:**
- One implementation of what an export contains and how the PDF is laid out, used by Android now
  and by iOS later.
- Android output unchanged, proven against the current code: CSV bytes and PDF pixels.
- iOS can turn a report into a PDF now.

**Non-Goals:**
- iOS strings, the export screen, saving and sharing files on iOS (Phase 3 and 4).
- Changing columns, amount format or file names.
- Larger exports in less memory (today's exports are built in memory too).

## Decisions

### D1. Pin today's output before replacing it
- `BaseExportStrategy`, `CsvExportStrategy` and `PdfExportStrategy` are copied into
  `src/legacyExport/kotlin/.../export/` as `LegacyBaseExportStrategy`, `LegacyCsvExportStrategy`
  and `LegacyPdfExportStrategy`, `internal`.
- The one edit: a constructor parameter `clock: Clock`, used where the code calls
  `Clock.System.now()`. The exported-on line is minute-precise, so without it a comparison
  could fail across a minute boundary.
- The directory is added to `androidHostTest` and `androidDeviceTest` (change 12's pattern), and
  opencsv becomes a dependency of those two source sets only.

*Alternative:* golden files recorded once. A PDF from `PdfDocument` isn't stable bytes across
devices and Android versions, and CSV dates depend on the locale; comparing with the running old
code under the same conditions is exact. Rejected.

### D2. A shared report model; the platform supplies the text
```kotlin
enum class ExportLabel { EXPORTED_ON, TOTAL_TRANSACTIONS, TOTAL_INCOME, TOTAL_EXPENSE, NET_BALANCE,
    DATE, TIME, TRANSACTION_TYPE, CATEGORY, CATEGORY_TYPE, FROM_ACCOUNT, ACCOUNT_TYPE, TO_ACCOUNT, AMOUNT, NOTES }

interface ExportText {
    fun label(label: ExportLabel): String
    fun date(instant: Instant): String
    fun time(instant: Instant): String
    fun amount(value: Double): String
    fun enumName(value: Enum<*>): String          // TransactionType, CategoryType, AccountType
    fun categoryName(category: Category): String  // localized for built-in categories
}

class ExportReport(
    val title: String,                               // "Expense Manager", as today
    val summary: List<Pair<String, String>>,
    val columns: List<String>,
    val rows: List<ExportRow>,
)
class ExportRow(val cells: List<String>, val amountSign: Int) // cells[AMOUNT_COLUMN] is formatted

class ExportReportBuilder(private val text: ExportText) {
    fun build(transactions: List<Transaction>, now: Instant): ExportReport
}
```
- Totals use `Double` sums in transaction order, exactly as today, so the formatted totals can't
  differ by a rounding step.
- `AndroidExportText(context)` uses the same `R.string` ids, `Instant.toCompleteDate()`,
  `toTimeAndMinutes()`, `toCapitalize()`, `localizedCategoryName` and the `%.2f` format, so the
  strings are the ones today's code produces.
- Free-text columns (category, from account, to account, notes) are marked in the model
  (`ExportColumns.FREE_TEXT`); the CSV writer guards them, the PDF doesn't, as today.

*Alternatives:*
- Share only the CSV writer: the PDF and iOS would rebuild the rows again. Rejected 30 Nov.
- Move the strings to composeResources now: pulls Phase 3 forward for 15 strings. Rejected 30 Nov.

### D3. A CSV writer matching opencsv byte for byte
```kotlin
object CsvWriter { fun encode(report: ExportReport): ByteArray }
```
- Every field in quotes; a `"` inside becomes `""`; fields joined with `,`; each row ends with
  `\n`, including the empty separator row (just `\n`); UTF-8, no BOM.
- Newlines and commas inside a field need nothing extra, since every field is quoted (opencsv
  does the same).
- `toCsvSafeText` moves to `commonMain` unchanged; `CsvSafeTextTest` moves to `commonTest`.

*Alternative:* RFC 4180 (quote when needed, CRLF). Spreadsheets read both, but files would differ
from what users got before. Rejected 30 Nov.

### D4. The PDF layout is shared; platforms only draw
```kotlin
enum class PdfStyle { TITLE, SUMMARY_LABEL, SUMMARY_VALUE, HEADER_TEXT, CELL, INCOME, EXPENSE }
enum class PdfFill { HEADER, ALT_ROW }
sealed interface PdfOp {
    data class Text(val text: String, val x: Float, val baseline: Float, val style: PdfStyle) : PdfOp
    data class Rect(val left: Float, val top: Float, val right: Float, val bottom: Float, val fill: PdfFill) : PdfOp
    data class Line(val x1: Float, val y1: Float, val x2: Float, val y2: Float) : PdfOp // 0.5 pt divider
}
class PdfPage(val ops: List<PdfOp>)
fun interface PdfTextMeasurer { fun width(text: String, style: PdfStyle): Float }

class PdfLayout(private val measure: PdfTextMeasurer) {
    fun layout(report: ExportReport): List<PdfPage>   // 842 x 595, top-left origin, as Canvas
}
```
- `PdfLayout` holds today's numbers (page size, margins, column widths, row heights, text
  offsets, the summary's 170 pt value column) and today's order of drawing, including the
  shaded-row reset on each new page and the clipping loop (drop the last character until
  `text…` fits).
- Each platform maps the styles to its fonts and the same colours: Android `Paint` with
  today's sizes, `isFakeBoldText` and colours; iOS CoreText fonts (system font, bold for the
  bold styles) at the same sizes.
- **Android:** `AndroidPdfRenderer.write(pages, output)` replays the operations on
  `PdfDocument` pages, and the measurer is `Paint.measureText`. Same calls, same order, so the
  pages are the same.
- **iOS:** `IosPdfRenderer.render(pages): ByteArray` uses `CGPDFContextCreate` with a
  `CFMutableData` consumer and draws text with `CTLineDraw` (flipping y, since CoreGraphics'
  origin is bottom-left). The measurer uses `CTLineGetTypographicBounds`. CoreGraphics and
  CoreText, not UIKit, so it runs in the test binary without an app.
- Fonts differ between platforms, so clipping can cut text at different characters on iOS. The
  layout (pages, rows, positions) is the same.

*Alternatives:*
- Android-only PDF, iOS in Phase 4: the layout would be written twice. Rejected 30 Nov.
- A pure Kotlin PDF writer: needs embedded fonts for the non-Latin languages the app supports.
  Rejected 30 Nov.
- UIKit's `UIGraphicsPDFRenderer`: simpler text drawing, but needs UIKit in tests; CoreText
  works everywhere. Kept as a fallback if CoreText interop gets out of hand.

### D5. Android wiring stays where it is
- `BaseExportStrategy` keeps `generateFile` (picked URI or cache `exports`) and gets the file
  name from the shared `exportFileName(type, clock)`.
- `CsvExportStrategy` = `ExportReportBuilder(AndroidExportText(context))` → `CsvWriter` → file.
  `PdfExportStrategy` = builder → `PdfLayout(paintMeasurer)` → `AndroidPdfRenderer` → file.
- Both take a `clock: Clock = Clock.System`; `KoinRepositoryModule` is unchanged unless the
  constructors need it.
- Logging and the `Resource.Error` on failure stay as they are.

### D6. How equivalence is checked
- **CSV (`androidHostTest`, Robolectric):** for `en`, `de` (comma decimal), `ar` (Arabic digits
  and text), `hi` and `ja`, and for transactions with quotes, commas, newlines, formula prefixes,
  emoji, an empty note, a transfer, built-in and user categories, and an empty list, the legacy
  and new strategies write to two files with the same fixed clock; the bytes must be equal.
- **PDF (`androidDeviceTest`):** 0, 1, 30 (one page) and 200 (several pages) transactions, with
  long names that clip and non-Latin text; both PDFs are opened with
  `android.graphics.pdf.PdfRenderer`, each page rendered to a bitmap at 2×, and the pixels must
  be equal, with the same page count.
- **Layout (`commonTest`):** a fake measurer (width = characters × 5) checks page breaks, header
  repetition, shading reset, clipping and the summary block.
- **iOS (`iosTest`):** the 200-transaction report renders to bytes that start with `%PDF`, and
  `CGPDFDocumentGetNumberOfPages` equals `layout(...).size`; text with accents, Arabic and
  Devanagari renders without error.

## Risks / Trade-offs

- **Android draws differently through the new path** (for example a changed `Paint` property or
  call order) → the pixel comparison on the phone fails; the renderer is a replay of today's
  calls.
- **Pixel comparison is flaky across renders** → both PDFs are rendered on the same device in the
  same run; if anti-aliasing differs anyway, compare per page with a zero-tolerance diff first and
  report the first differing pixel, and stop and ask before allowing any tolerance.
- **Robolectric's resource or locale handling differs from a phone** → both old and new code run
  under the same Robolectric locale, so the comparison stays valid; the phone smoke test covers
  the real device.
- **CoreText interop from Kotlin/Native is verbose** (CF types, bridging) → it's contained in one
  file; if it doesn't work in the test binary, fall back to `UIGraphicsPDFRenderer` (D4) and ask
  first.
- **opencsv removal breaks something else** → it's only used by `CsvExportStrategy` today
  (checked); the full build in final verification confirms it.

## Migration Plan

1. Group 1: the legacy copies and their source directory; opencsv moved to the test source sets
   (still in main too until group 2). Android unchanged and green.
2. Group 2: `ExportText`, the report model and builder, `CsvWriter`, `AndroidExportText`; the CSV
   strategy uses them; opencsv out of main; common and equivalence tests.
3. Group 3: `PdfLayout`, `AndroidPdfRenderer`, the PDF strategy on them; `PdfLayoutTest`; the
   device pixel comparison.
4. Group 4: `IosPdfRenderer` and the CoreText measurer; the iOS test.
5. Group 5: docs. Group 6: final verification with a phone test.

**Rollback:** revert the commits. Exports aren't stored, so nothing needs migrating.

## Found while applying

- The pinned exporters live in their own package (`…export.legacy`): the old top-level helpers
  (`toTrimAmount`, `toCsvSafeText`) would otherwise clash with the shared ones.
- `ExportRow` carries the signed amount (`signedAmount: Double`), not only a sign: the PDF picks the
  colour with `signedAmount < 0`, as before, so a zero expense (`-0.0`) stays green.
- KMP device tests (`androidDeviceTest`) don't compile `commonTest`; the export test transactions
  moved to `src/exportTestData/kotlin`, added to both `commonTest` and `androidDeviceTest`.
- Both legacy and new strategies write `expense_manager_<same millis>.<ext>` with the fixed clock, so
  the equivalence tests read or copy each file before the next export.
- CSV bytes matched opencsv in all five locales on the first run, and the Android PDF matched the
  previous one pixel for pixel on a Pixel 6a on the first run.
- `IosPdfRenderer` worked with CoreText on the first simulator run; the `UIGraphicsPDFRenderer`
  fallback wasn't needed. `bundleRelease` passed R8 without opencsv and without new rules.
