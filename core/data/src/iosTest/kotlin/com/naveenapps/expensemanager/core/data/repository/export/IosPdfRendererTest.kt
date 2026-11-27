package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.data.repository.export.ExportTestData.NOW
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.CoreFoundation.CFDataCreate
import platform.CoreFoundation.CFRelease
import platform.CoreGraphics.CGDataProviderCreateWithCFData
import platform.CoreGraphics.CGDataProviderRelease
import platform.CoreGraphics.CGPDFDocumentCreateWithProvider
import platform.CoreGraphics.CGPDFDocumentGetNumberOfPages
import platform.CoreGraphics.CGPDFDocumentRelease

@OptIn(ExperimentalForeignApi::class)
class IosPdfRendererTest {

    private val renderer = IosPdfRenderer()

    private fun report(transactions: Int) = ExportReportBuilder(FakeExportText()).build(ExportTestData.tricky() + ExportTestData.many(transactions), NOW)

    /** The page count CoreGraphics reads back from [bytes]. */
    private fun pageCount(bytes: ByteArray): Int {
        val data = bytes.usePinned { CFDataCreate(null, it.addressOf(0).reinterpret(), bytes.size.toLong()) }
        assertNotNull(data)
        val provider = CGDataProviderCreateWithCFData(data)
        val document = CGPDFDocumentCreateWithProvider(provider)
        try {
            assertNotNull(document, "CoreGraphics can't open the PDF")
            return CGPDFDocumentGetNumberOfPages(document).toInt()
        } finally {
            CGPDFDocumentRelease(document)
            CGDataProviderRelease(provider)
            CFRelease(data)
        }
    }

    @Test
    fun rendersAValidPdfWithThePagesTheLayoutPredicts() {
        val report = report(200)
        val pages = PdfLayout(renderer.measurer).layout(report)

        val bytes = renderer.render(pages)

        assertEquals("%PDF", bytes.copyOf(4).decodeToString())
        assertTrue(pages.size > 1)
        assertEquals(pages.size, pageCount(bytes))
    }

    @Test
    fun emptyReportIsOnePage() {
        val bytes = renderer.render(ExportReportBuilder(FakeExportText()).build(emptyList(), NOW))

        assertEquals(1, pageCount(bytes))
    }

    @Test
    fun measuresEveryScript() {
        listOf("abc", "Café", "قهوة", "चाय", "コーヒー", "☕🎉").forEach { text ->
            assertTrue(renderer.measurer.width(text, PdfStyle.CELL) > 0f, "width of $text")
        }
        assertEquals(0f, renderer.measurer.width("", PdfStyle.CELL))
        assertTrue(renderer.measurer.width("Total", PdfStyle.TITLE) > renderer.measurer.width("Total", PdfStyle.CELL))
    }

    @Test
    fun longTextIsClippedToItsColumn() {
        val pages = PdfLayout(renderer.measurer).layout(report(1))
        val notes = pages.first().ops.filterIsInstance<PdfOp.Text>().last()

        assertTrue(notes.text.endsWith("…"))
        assertTrue(renderer.measurer.width(notes.text, notes.style) <= PdfLayout.COLUMN_WIDTHS.last() - 6f)
    }
}
