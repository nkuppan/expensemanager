package com.naveenapps.expensemanager.core.data.repository.export

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import platform.CoreFoundation.*
import platform.CoreGraphics.*
import platform.CoreText.*

/**
 * Draws [PdfLayout] pages into a PDF in memory with CoreGraphics and CoreText (design D4). No
 * UIKit, so it also runs in the test binary. The layout's origin is the top left, as on Android,
 * so each page flips the coordinate system and the text matrix.
 *
 * Fonts are the system font (bold for the bold styles) at the layout's sizes; they differ from
 * Android's, so clipping may cut text at a different character, but pages, rows and positions are
 * the same.
 */
@OptIn(ExperimentalForeignApi::class)
class IosPdfRenderer {

    /** Widths as CoreText will draw them, for [PdfLayout]. */
    val measurer = PdfTextMeasurer { text, style ->
        if (text.isEmpty()) {
            0f
        } else {
            withLine(text, style) { line -> CTLineGetTypographicBounds(line, null, null, null).toFloat() }
        }
    }

    /** Lays out [report] and renders it: the bytes of a PDF file. */
    fun render(report: ExportReport): ByteArray = render(PdfLayout(measurer).layout(report))

    fun render(pages: List<PdfPage>): ByteArray {
        val data = CFDataCreateMutable(null, 0) ?: error("CFDataCreateMutable failed")
        try {
            val consumer = CGDataConsumerCreateWithCFData(data) ?: error("CGDataConsumerCreateWithCFData failed")
            val context = CGPDFContextCreate(consumer, CGRectMake(0.0, 0.0, PAGE_WIDTH, PAGE_HEIGHT), null)
            CGDataConsumerRelease(consumer)
            context ?: error("CGPDFContextCreate failed")
            try {
                pages.forEach { page ->
                    CGPDFContextBeginPage(context, null)
                    CGContextSaveGState(context)
                    // Top-left origin, y down, as the layout and Android's Canvas.
                    CGContextTranslateCTM(context, 0.0, PAGE_HEIGHT)
                    CGContextScaleCTM(context, 1.0, -1.0)
                    CGContextSetTextMatrix(context, CGAffineTransformMakeScale(1.0, -1.0))
                    page.ops.forEach { op -> draw(context, op) }
                    CGContextRestoreGState(context)
                    CGPDFContextEndPage(context)
                }
                CGPDFContextClose(context)
            } finally {
                CGContextRelease(context)
            }
            val length = CFDataGetLength(data).toInt()
            val bytes = CFDataGetBytePtr(data) ?: return ByteArray(0)
            return bytes.reinterpret<ByteVar>().readBytes(length)
        } finally {
            CFRelease(data)
        }
    }

    private fun draw(context: CGContextRef, op: PdfOp) {
        when (op) {
            is PdfOp.Text -> if (op.text.isNotEmpty()) {
                withLine(op.text, op.style) { line ->
                    CGContextSetTextPosition(context, op.x.toDouble(), op.baseline.toDouble())
                    CTLineDraw(line, context)
                }
            }

            is PdfOp.Rect -> {
                CGContextSetFillColorWithColor(context, fillColors.getValue(op.fill))
                CGContextFillRect(
                    context,
                    CGRectMake(op.left.toDouble(), op.top.toDouble(), (op.right - op.left).toDouble(), (op.bottom - op.top).toDouble()),
                )
            }

            is PdfOp.Line -> {
                CGContextSetStrokeColorWithColor(context, dividerColor)
                CGContextSetLineWidth(context, PdfLayout.DIVIDER_WIDTH.toDouble())
                CGContextMoveToPoint(context, op.x1.toDouble(), op.y1.toDouble())
                CGContextAddLineToPoint(context, op.x2.toDouble(), op.y2.toDouble())
                CGContextStrokePath(context)
            }
        }
    }

    /** Builds a CoreText line for [text] in [style], passes it to [block] and releases it. */
    private fun <T> withLine(text: String, style: PdfStyle, block: (CTLineRef) -> T): T {
        val string = CFStringCreateWithCString(null, text, kCFStringEncodingUTF8) ?: error("CFStringCreateWithCString failed")
        try {
            val attributed = CFAttributedStringCreate(null, string, attributes.getValue(style)) ?: error("CFAttributedStringCreate failed")
            try {
                val line = CTLineCreateWithAttributedString(attributed) ?: error("CTLineCreateWithAttributedString failed")
                try {
                    return block(line)
                } finally {
                    CFRelease(line)
                }
            } finally {
                CFRelease(attributed)
            }
        } finally {
            CFRelease(string)
        }
    }

    private companion object {
        val PAGE_WIDTH: Double = PdfLayout.PAGE_WIDTH.toDouble()
        val PAGE_HEIGHT: Double = PdfLayout.PAGE_HEIGHT.toDouble()

        fun color(rgb: Int): CGColorRef = CGColorCreateSRGB(
            ((rgb shr 16) and 0xFF) / 255.0,
            ((rgb shr 8) and 0xFF) / 255.0,
            (rgb and 0xFF) / 255.0,
            1.0,
        ) ?: error("CGColorCreateSRGB failed")

        // A handful of fonts, colours and attribute dictionaries, made once for the process.
        val fillColors: Map<PdfFill, CGColorRef> by lazy { PdfFill.entries.associateWith { color(it.rgb) } }
        val dividerColor: CGColorRef by lazy { color(PdfLayout.DIVIDER_RGB) }

        val attributes: Map<PdfStyle, CFDictionaryRef> by lazy {
            PdfStyle.entries.associateWith { style ->
                val fontType = if (style.bold) kCTFontUIFontEmphasizedSystem else kCTFontUIFontSystem
                val font = CTFontCreateUIFontForLanguage(fontType, style.size.toDouble(), null)
                    ?: error("CTFontCreateUIFontForLanguage failed")
                val dictionary = CFDictionaryCreateMutable(null, 2, kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr)
                    ?: error("CFDictionaryCreateMutable failed")
                CFDictionarySetValue(dictionary, kCTFontAttributeName, font)
                val foreground = color(style.rgb)
                CFDictionarySetValue(dictionary, kCTForegroundColorAttributeName, foreground)
                CFRelease(foreground)
                CFRelease(font)
                dictionary
            }
        }
    }
}
