package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.data.repository.export.ExportTestData.NOW
import com.naveenapps.expensemanager.core.model.Tag
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PdfLayoutTest {

    /** Five points per character, whatever the style. */
    private val layout = PdfLayout { text, _ -> text.length * 5f }

    private fun report(rows: Int) = ExportReportBuilder(FakeExportText()).build(ExportTestData.many(rows), NOW)

    private val rowStyles = setOf(PdfStyle.CELL, PdfStyle.INCOME, PdfStyle.EXPENSE)

    /** First-column texts of the data rows on [page], top to bottom. */
    private fun rowStarts(page: PdfPage) = page.ops.filterIsInstance<PdfOp.Text>()
        .filter { it.style in rowStyles && it.x == PdfLayout.MARGIN + 4f }

    @Test
    fun firstPageHasTitleSummaryDividerAndHeader() {
        val pages = layout.layout(report(0))

        assertEquals(1, pages.size)
        val ops = pages.single().ops
        assertEquals(PdfOp.Text(EXPORT_TITLE, 32f, 46f, PdfStyle.TITLE), ops[0])
        assertEquals(PdfOp.Text("EXPORTED_ON", 32f, 58f, PdfStyle.SUMMARY_LABEL), ops[1])
        assertEquals(PdfOp.Text("2026-03-14 09:26", 202f, 58f, PdfStyle.SUMMARY_VALUE), ops[2])
        assertEquals(PdfOp.Text("NET_BALANCE", 32f, 114f, PdfStyle.SUMMARY_LABEL), ops[9])
        assertEquals(PdfOp.Line(32f, 132f, 810f, 132f), ops[11])
        assertEquals(PdfOp.Rect(32f, 142f, 810f, 164f, PdfFill.HEADER), ops[12])
        val headerTexts = ops.filterIsInstance<PdfOp.Text>().filter { it.style == PdfStyle.HEADER_TEXT }
        assertEquals(ExportColumns.COUNT, headerTexts.size)
        assertEquals(36f, headerTexts.first().x)
        assertEquals(157f, headerTexts.first().baseline)
        assertTrue(rowStarts(pages.single()).isEmpty())
    }

    @Test
    fun columnsAddUpToTheContentWidth() {
        assertEquals(PdfLayout.CONTENT_WIDTH, PdfLayout.COLUMN_WIDTHS.sum())
        assertEquals(220f, PdfLayout.COLUMN_WIDTHS.last())
    }

    @Test
    fun tagsTakeTheirColumnFromTheNotes() {
        assertEquals(PdfLayout.CONTENT_WIDTH, PdfLayout.COLUMN_WIDTHS_WITH_TAGS.sum())
        assertEquals(PdfLayout.COLUMN_WIDTHS.take(9), PdfLayout.COLUMN_WIDTHS_WITH_TAGS.take(9))

        val tagged = ExportTestData.many(2).map { it.copy(tags = listOf(Tag("1", "Trip", NOW, NOW))) }
        val texts = layout.layout(ExportReportBuilder(FakeExportText()).build(tagged, NOW))
            .single().ops.filterIsInstance<PdfOp.Text>()

        assertEquals(ExportColumns.COUNT + 1, texts.count { it.style == PdfStyle.HEADER_TEXT })
        assertEquals("Trip", texts.last().text)
        assertEquals(PdfLayout.MARGIN + 4f + PdfLayout.CONTENT_WIDTH - 90f, texts.last().x)
    }

    @Test
    fun pageBreaksRepeatTheHeaderAndKeepRowsAboveTheMargin() {
        val pages = layout.layout(report(200))

        // 22 rows fit under the summary, 28 on every later page: 22 + 6 * 28 + 10.
        assertEquals(8, pages.size)
        assertEquals(listOf(22, 28, 28, 28, 28, 28, 28, 10), pages.map { rowStarts(it).size })
        pages.drop(1).forEach { page ->
            assertEquals(PdfOp.Rect(32f, 32f, 810f, 54f, PdfFill.HEADER), page.ops.first())
        }
        pages.forEach { page ->
            assertTrue(page.ops.filterIsInstance<PdfOp.Line>().all { it.y1 <= PdfLayout.PAGE_HEIGHT - PdfLayout.MARGIN })
            assertTrue(rowStarts(page).all { it.baseline <= PdfLayout.PAGE_HEIGHT - PdfLayout.MARGIN })
        }
    }

    @Test
    fun shadingStartsAgainOnEveryPage() {
        val pages = layout.layout(report(60))

        pages.forEach { page ->
            val firstRowIndex = page.ops.indexOf(rowStarts(page).first())
            val shadedBefore = page.ops.take(firstRowIndex).filterIsInstance<PdfOp.Rect>().count { it.fill == PdfFill.ALT_ROW }
            assertEquals(0, shadedBefore, "first row of a page is unshaded")
            val shaded = page.ops.filterIsInstance<PdfOp.Rect>().count { it.fill == PdfFill.ALT_ROW }
            assertEquals(rowStarts(page).size / 2, shaded)
        }
    }

    @Test
    fun amountsAreColouredBySign() {
        val ops = layout.layout(report(3)).single().ops.filterIsInstance<PdfOp.Text>()

        // many(): row 0 is income, rows 1 and 2 expenses.
        assertEquals(listOf(PdfStyle.INCOME, PdfStyle.EXPENSE, PdfStyle.EXPENSE), ops.filter { it.style in setOf(PdfStyle.INCOME, PdfStyle.EXPENSE) }.map { it.style })
    }

    @Test
    fun textIsClippedWithAnEllipsis() {
        assertEquals("abc", layout.clip("abc", 30f, PdfStyle.CELL))
        assertEquals("abcdef", layout.clip("abcdef", 30f, PdfStyle.CELL))
        assertEquals("abcde…", layout.clip("abcdefghij", 30f, PdfStyle.CELL))
        assertEquals("", layout.clip("abcdefghij", 4f, PdfStyle.CELL))
    }

    @Test
    fun longCellsAreClippedToTheirColumn() {
        val texts = layout.layout(report(1)).single().ops.filterIsInstance<PdfOp.Text>()
        val notes = texts.last()

        assertTrue(notes.text.endsWith("…"))
        assertTrue(notes.text.length * 5f <= PdfLayout.COLUMN_WIDTHS.last() - 6f)
    }
}
