package com.naveenapps.expensemanager.core.data.repository.export

/**
 * Text styles of the PDF: size in points, bold, and colour as 0xRRGGBB. The values are the ones
 * the Android exporter used before the layout was shared; each platform maps them to its fonts.
 */
enum class PdfStyle(val size: Float, val bold: Boolean, val rgb: Int) {
    TITLE(16f, true, 0x000000),
    SUMMARY_LABEL(9f, true, 0x505050),
    SUMMARY_VALUE(9f, false, 0x000000),
    HEADER_TEXT(8f, true, 0xFFFFFF),
    CELL(8f, false, 0x000000),
    INCOME(8f, false, 0x1B803E),
    EXPENSE(8f, false, 0xB91C1C),
}

/** Filled rectangles: the column header and every other row. */
enum class PdfFill(val rgb: Int) {
    HEADER(0x282828),
    ALT_ROW(0xF6F6F6),
}

/** One drawing step, in points with the origin at the top left (as Android's Canvas). */
sealed interface PdfOp {
    /** [baseline] is the y of the text's baseline. */
    data class Text(val text: String, val x: Float, val baseline: Float, val style: PdfStyle) : PdfOp

    data class Rect(val left: Float, val top: Float, val right: Float, val bottom: Float, val fill: PdfFill) : PdfOp

    /** A divider: [PdfLayout.DIVIDER_RGB], [PdfLayout.DIVIDER_WIDTH] wide. */
    data class Line(val x1: Float, val y1: Float, val x2: Float, val y2: Float) : PdfOp
}

class PdfPage(val ops: List<PdfOp>)

/** Width of [text] drawn in [style], in points, as the platform will draw it. */
fun interface PdfTextMeasurer {
    fun width(text: String, style: PdfStyle): Float
}

/**
 * Lays out a report on A4 landscape pages: the title and summary on the first page, the column
 * header on every page, rows shaded alternately (again from the first row of each page), text
 * clipped with "…" to its column. Numbers, order and float arithmetic follow the previous Android
 * exporter exactly, so Android draws the same pixels (PdfLegacyEquivalenceTest).
 */
class PdfLayout(private val measure: PdfTextMeasurer) {

    fun layout(report: ExportReport): List<PdfPage> {
        val widths = if (report.currencyColumns.isEmpty()) COLUMN_WIDTHS else MULTI_CURRENCY_COLUMN_WIDTHS
        val pages = mutableListOf<PdfPage>()
        var ops = mutableListOf<PdfOp>()
        var y = MARGIN

        ops += PdfOp.Text(report.title, MARGIN, y + 14f, PdfStyle.TITLE)
        y += 26f

        report.summary.forEach { (label, value) ->
            ops += PdfOp.Text(label, MARGIN, y, PdfStyle.SUMMARY_LABEL)
            ops += PdfOp.Text(value, MARGIN + 170f, y, PdfStyle.SUMMARY_VALUE)
            y += 14f
        }

        y += 4f
        ops += PdfOp.Line(MARGIN, y, MARGIN + CONTENT_WIDTH, y)
        y += 10f

        ops.columnHeaders(report.columns, y, widths)
        y += HEADER_ROW_HEIGHT

        var pageRowIndex = 0
        report.rows.forEach { row ->
            if (y + ROW_HEIGHT > PAGE_HEIGHT - MARGIN) {
                pages += PdfPage(ops)
                ops = mutableListOf()
                y = MARGIN
                ops.columnHeaders(report.columns, y, widths)
                y += HEADER_ROW_HEIGHT
                pageRowIndex = 0
            }
            ops.dataRow(row, pageRowIndex++, y, widths)
            y += ROW_HEIGHT
        }

        pages += PdfPage(ops)
        return pages
    }

    private fun MutableList<PdfOp>.columnHeaders(columns: List<String>, yTop: Float, widths: FloatArray) {
        this += PdfOp.Rect(MARGIN, yTop, MARGIN + CONTENT_WIDTH, yTop + HEADER_ROW_HEIGHT, PdfFill.HEADER)
        var x = MARGIN + 4f
        columns.forEachIndexed { i, label ->
            this += PdfOp.Text(clip(label, widths[i] - 6f, PdfStyle.HEADER_TEXT), x, yTop + 15f, PdfStyle.HEADER_TEXT)
            x += widths[i]
        }
    }

    private fun MutableList<PdfOp>.dataRow(row: ExportRow, rowIndex: Int, yTop: Float, widths: FloatArray) {
        if (rowIndex % 2 == 1) {
            this += PdfOp.Rect(MARGIN, yTop, MARGIN + CONTENT_WIDTH, yTop + ROW_HEIGHT, PdfFill.ALT_ROW)
        }
        var x = MARGIN + 4f
        row.cells.forEachIndexed { i, cell ->
            val style = if (i == ExportColumns.AMOUNT) {
                if (row.signedAmount < 0) PdfStyle.EXPENSE else PdfStyle.INCOME
            } else {
                PdfStyle.CELL
            }
            this += PdfOp.Text(clip(if (i == ExportColumns.AMOUNT) row.amountWithCurrency else cell, widths[i] - 6f, style), x, yTop + ROW_HEIGHT - 5f, style)
            x += widths[i]
        }
        this += PdfOp.Line(MARGIN, yTop + ROW_HEIGHT, MARGIN + CONTENT_WIDTH, yTop + ROW_HEIGHT)
    }

    /** The longest prefix of [text] that fits with "…" after it; [text] itself if it fits. */
    internal fun clip(text: String, maxWidth: Float, style: PdfStyle): String {
        if (measure.width(text, style) <= maxWidth) return text
        var result = text
        while (result.isNotEmpty() && measure.width("$result…", style) > maxWidth) {
            result = result.dropLast(1)
        }
        return if (result.isEmpty()) "" else "$result…"
    }

    companion object {
        /** A4 landscape. */
        const val PAGE_WIDTH = 842
        const val PAGE_HEIGHT = 595
        const val MARGIN = 32f
        const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2
        const val ROW_HEIGHT = 18f
        const val HEADER_ROW_HEIGHT = 22f
        const val DIVIDER_RGB = 0xDCDCDC
        const val DIVIDER_WIDTH = 0.5f

        private val FIXED_WIDTHS = floatArrayOf(85f, 38f, 55f, 75f, 55f, 75f, 55f, 65f, 55f)

        /** The nine fixed columns, then notes taking the rest of the line. */
        val COLUMN_WIDTHS: FloatArray = FIXED_WIDTHS + floatArrayOf(CONTENT_WIDTH - FIXED_WIDTHS.sum())

        private const val MULTI_CURRENCY_EXTRA = 85f

        /** With several currencies the amount also names them, so it takes some of the notes' width. */
        val MULTI_CURRENCY_COLUMN_WIDTHS: FloatArray = COLUMN_WIDTHS.copyOf().also {
            it[ExportColumns.AMOUNT] += MULTI_CURRENCY_EXTRA
            it[ExportColumns.NOTES] -= MULTI_CURRENCY_EXTRA
        }
    }
}
