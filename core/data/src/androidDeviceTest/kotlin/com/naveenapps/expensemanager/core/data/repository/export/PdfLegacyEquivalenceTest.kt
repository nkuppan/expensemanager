package com.naveenapps.expensemanager.core.data.repository.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.naveenapps.expensemanager.core.common.utils.DateTimeDisplaySettings
import com.naveenapps.expensemanager.core.data.repository.export.legacy.LegacyPdfExportStrategy
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The shared PDF layout drawn by AndroidPdfRenderer against the previous PdfDocument exporter
 * (design D6): same transactions, same clock; every page rendered at 2x must have equal pixels.
 * Runs on a device: ./gradlew :core:data:connectedAndroidDeviceTest
 */
@RunWith(AndroidJUnit4::class)
class PdfLegacyEquivalenceTest {

    // The legacy exporter's formats ("November 30, 2026", 24-hour): with these chosen in Settings
    // the PDF must stay pixel-identical. Other choices change only the date and time text.
    @Before
    fun useTheOriginalFormats() {
        DateTimeDisplaySettings.set(DateTimeFormat(DateFormatType.LONG_MONTH_DAY_YEAR, TimeFormatType.TWENTY_FOUR_HOUR))
    }

    @After
    fun restoreFormats() {
        DateTimeDisplaySettings.set(DateTimeFormat())
    }

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun noTransactions() = assertSamePixels("empty", emptyList())

    @Test
    fun oneTransaction() = assertSamePixels("one", ExportTestData.many(1))

    @Test
    fun onePageWithTrickyText() = assertSamePixels("thirty", ExportTestData.tricky() + ExportTestData.many(21))

    @Test
    fun severalPages() = assertSamePixels("two-hundred", ExportTestData.many(200))

    private fun Resource<ExportData>.copyTo(target: File): File {
        if (this !is Resource.Success) fail("export failed: $this")
        File((this as Resource.Success).data.filePath!!).copyTo(target, overwrite = true)
        return target
    }

    private fun assertSamePixels(name: String, transactions: List<Transaction>) {
        val dir = File(context.cacheDir, "pdf-equivalence").apply { mkdirs() }
        // Both write expense_manager_<same millis>.pdf, so copy each before the next export.
        val legacy = LegacyPdfExportStrategy(context, ExportTestData.fixedClock).export(null, transactions)
            .copyTo(File(dir, "$name-legacy.pdf"))
        val shared = PdfExportStrategy(context, ExportTestData.fixedClock).export(null, transactions)
            .copyTo(File(dir, "$name-shared.pdf"))

        val legacyPages = render(legacy)
        val sharedPages = render(shared)
        assertTrue(legacyPages.isNotEmpty())
        assertEquals("page count ($name)", legacyPages.size, sharedPages.size)
        legacyPages.zip(sharedPages).forEachIndexed { index, (old, new) ->
            if (!old.sameAs(new)) fail("page ${index + 1} of $name differs: ${firstDifference(old, new)}")
        }
    }

    private fun render(file: File): List<Bitmap> {
        val renderer = PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY))
        try {
            return List(renderer.pageCount) { index ->
                val page = renderer.openPage(index)
                try {
                    Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888).also { bitmap ->
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                } finally {
                    page.close()
                }
            }
        } finally {
            renderer.close()
        }
    }

    private fun firstDifference(old: Bitmap, new: Bitmap): String {
        if (old.width != new.width || old.height != new.height) {
            return "size ${old.width}x${old.height} vs ${new.width}x${new.height}"
        }
        for (y in 0 until old.height) {
            for (x in 0 until old.width) {
                val a = old.getPixel(x, y)
                val b = new.getPixel(x, y)
                if (a != b) return "first at ($x, $y): #${Integer.toHexString(a)} vs #${Integer.toHexString(b)}"
            }
        }
        return "no differing pixel found"
    }
}
