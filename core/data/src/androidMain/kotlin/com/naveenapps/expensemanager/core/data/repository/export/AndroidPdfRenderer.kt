package com.naveenapps.expensemanager.core.data.repository.export

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.OutputStream

/**
 * Draws [PdfLayout] pages with Android's PdfDocument, with the same Paint settings the exporter
 * used before the layout was shared (anti-aliased, fake bold, the style's size and colour).
 */
internal class AndroidPdfRenderer {

    private val textPaints: Map<PdfStyle, Paint> = PdfStyle.entries.associateWith { style ->
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = style.size
            isFakeBoldText = style.bold
            color = opaque(style.rgb)
        }
    }

    private val fillPaints: Map<PdfFill, Paint> = PdfFill.entries.associateWith { fill ->
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = opaque(fill.rgb)
        }
    }

    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = opaque(PdfLayout.DIVIDER_RGB)
        strokeWidth = PdfLayout.DIVIDER_WIDTH
    }

    val measurer = PdfTextMeasurer { text, style -> textPaints.getValue(style).measureText(text) }

    fun write(pages: List<PdfPage>, output: OutputStream) {
        val document = PdfDocument()
        try {
            pages.forEachIndexed { index, page ->
                val info = PdfDocument.PageInfo.Builder(PdfLayout.PAGE_WIDTH, PdfLayout.PAGE_HEIGHT, index + 1).create()
                val pdfPage = document.startPage(info)
                pdfPage.canvas.draw(page)
                document.finishPage(pdfPage)
            }
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun Canvas.draw(page: PdfPage) {
        page.ops.forEach { op ->
            when (op) {
                is PdfOp.Text -> drawText(op.text, op.x, op.baseline, textPaints.getValue(op.style))
                is PdfOp.Rect -> drawRect(op.left, op.top, op.right, op.bottom, fillPaints.getValue(op.fill))
                is PdfOp.Line -> drawLine(op.x1, op.y1, op.x2, op.y2, dividerPaint)
            }
        }
    }

    private fun opaque(rgb: Int): Int = rgb or OPAQUE

    private companion object {
        const val OPAQUE = -0x1000000 // 0xFF000000
    }
}
