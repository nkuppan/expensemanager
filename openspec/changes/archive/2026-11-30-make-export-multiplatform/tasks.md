# Tasks: make-export-multiplatform

## 1. Pin today's exporters (design D1)

- [x] 1.1 Copy `BaseExportStrategy.kt`, `CsvExportStrategy.kt` and `PdfExportStrategy.kt` into `core/data/src/legacyExport/kotlin/.../export/` as `LegacyBaseExportStrategy`, `LegacyCsvExportStrategy`, `LegacyPdfExportStrategy` (`internal`, marked as the pinned reference); the only edit is a `clock: Clock` constructor parameter replacing `Clock.System`
- [x] 1.2 `core/data/build.gradle.kts`: add `src/legacyExport/kotlin` to `androidHostTest` and `androidDeviceTest`; opencsv as a dependency of both test source sets (it stays in `androidMain` until group 2)
- [x] 1.3 Verify: `./gradlew :core:data:testAndroidHostTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 2. Shared report and CSV (design D2, D3, D5)

- [x] 2.1 `commonMain/…/repository/export/`: `ExportLabel`, `ExportText`, `ExportReport`, `ExportRow`, `ExportColumns` (indices, free-text columns), `ExportReportBuilder`, `exportFileName(type, clock)`; `toCsvSafeText` moved here unchanged
- [x] 2.2 `CsvWriter.encode(report): ByteArray` (all fields quoted, `""`, `\n`, UTF-8 without BOM, guard on free-text columns)
- [x] 2.3 androidMain: `AndroidExportText(context)` (same `R.string` ids, core:common date helpers, `toCapitalize`, `localizedCategoryName`, `%.2f` with `Locale.getDefault()`); `BaseExportStrategy` and `CsvExportStrategy` on the shared code with a `clock` parameter; opencsv removed from `androidMain`
- [x] 2.4 Tests: `CsvWriterTest`, `ExportReportBuilderTest` and `CsvSafeTextTest` (moved) in `commonTest`; `CsvLegacyEquivalenceTest` in `androidHostTest` (locales `en`, `de`, `ar`, `hi`, `ja`; quotes, commas, newlines, formula prefixes, emoji, empty note, transfer, built-in and user categories, empty list; same fixed clock; bytes equal)
- [x] 2.5 Verify: `./gradlew :core:data:testAndroidHostTest :core:data:iosSimulatorArm64Test assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 3. Shared PDF layout on Android (design D4, D6)

- [x] 3.1 `commonMain`: `PdfStyle`, `PdfFill`, `PdfOp`, `PdfPage`, `PdfTextMeasurer`, `PdfLayout` with today's page size, margins, column widths, row heights, offsets, drawing order, shading reset and clipping
- [x] 3.2 androidMain: `AndroidPdfRenderer.write(pages, output)` (today's `Paint` sizes, bold flags and colours) and the `Paint.measureText` measurer; `PdfExportStrategy` on them with a `clock` parameter
- [x] 3.3 Tests: `PdfLayoutTest` (commonTest, fake measurer: page breaks, repeated header, shading reset, clipping, summary); `PdfLegacyEquivalenceTest` (androidDeviceTest: 0, 1, 30 and 200 transactions with clipped and non-Latin text; both PDFs rendered with `PdfRenderer` at 2×; same page count, equal pixels, first differing pixel reported)
- [x] 3.4 Verify: `./gradlew :core:data:testAndroidHostTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green, then `./gradlew :core:data:connectedAndroidDeviceTest >> build-log.txt 2>&1` passes with the phone connected

## 4. iOS PDF (design D4)

- [x] 4.1 iosMain: `IosPdfRenderer.render(pages): ByteArray` with `CGPDFContextCreate` and CoreText (`CTLineDraw`, y flipped), and the `CTLineGetTypographicBounds` measurer; system font and bold system font at today's sizes and colours
- [x] 4.2 `IosPdfRendererTest` (iosTest): 200-transaction report with accented, Arabic and Devanagari text; bytes start with `%PDF`; page count from `CGPDFDocument` equals `PdfLayout`'s
- [x] 4.3 Verify: `./gradlew :core:data:allTests > build-log.txt 2>&1` passes on `iosSimulatorArm64` and the Android host

## 5. Docs

- [x] 5.1 CLAUDE.md: export section (shared report, CSV and PDF layout; what the platform supplies; the legacy copies and equivalence tests that any export change must keep green)
- [x] 5.2 Update `claude/kmp-migration-roadmap.md` (change 13; Koin wiring for iOS next)

## 6. Final verification

- [x] 6.1 Full Android build: `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 6.2 Release build (R8): `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds
- [x] 6.3 iOS: `allTests` for every shared module passes
- [x] 6.4 Smoke test on an Android device: export CSV and PDF for a date range and for selected accounts, both to a picked file and through share; open the CSV in a spreadsheet app and the PDF in a viewer; compare with an export from the previous build; repeat once in another app language (e.g. German)
- [x] 6.5 `openspec validate make-export-multiplatform --strict` passes; then archive the change
