package com.naveenapps.expensemanager.core.data.repository.export

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.naveenapps.expensemanager.core.common.utils.DateTimeDisplaySettings
import com.naveenapps.expensemanager.core.data.repository.export.legacy.LegacyCsvExportStrategy
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import java.io.File
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The shared CSV export against the previous opencsv exporter (design D6): same transactions,
 * same locale, same clock, same bytes.
 */
@RunWith(AndroidJUnit4::class)
class CsvLegacyEquivalenceTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val originalLocale: Locale = Locale.getDefault()

    // The legacy exporter wrote "November 30, 2026" and 24-hour times. With those formats chosen in
    // Settings the shared exporter must still give the same bytes; other choices change only the
    // date and time columns (exportFollowsTheChosenDateFormat).
    @Before
    fun useTheOriginalFormats() {
        DateTimeDisplaySettings.set(DateTimeFormat(DateFormatType.LONG_MONTH_DAY_YEAR, TimeFormatType.TWENTY_FOUR_HOUR))
    }

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
        DateTimeDisplaySettings.set(DateTimeFormat())
    }

    private fun Resource<ExportData>.bytes(): ByteArray {
        val success = assertIs<Resource.Success<ExportData>>(this)
        return File(success.data.filePath!!).readBytes()
    }

    private fun assertSameBytes(languageTag: String, transactions: List<Transaction>) {
        Locale.setDefault(Locale.forLanguageTag(languageTag))
        // Both write expense_manager_<same millis>.csv, so read each file before the next export.
        val legacy = LegacyCsvExportStrategy(context, ExportTestData.fixedClock).export(null, transactions).bytes()
        val shared = CsvExportStrategy(context, ExportTestData.fixedClock).export(null, transactions).bytes()

        assertTrue(legacy.isNotEmpty())
        assertEquals(legacy.decodeToString(), shared.decodeToString(), "CSV text differs for $languageTag")
        assertTrue(legacy.contentEquals(shared), "CSV bytes differ for $languageTag")
    }

    @Test
    @Config(qualifiers = "en")
    fun english() {
        assertSameBytes("en", ExportTestData.tricky())
        assertSameBytes("en", ExportTestData.many(50))
        assertSameBytes("en", emptyList())
    }

    @Test
    @Config(qualifiers = "de")
    fun germanCommaDecimals() {
        assertSameBytes("de", ExportTestData.tricky())
        assertSameBytes("de", emptyList())
    }

    @Test
    @Config(qualifiers = "ar")
    fun arabic() {
        assertSameBytes("ar", ExportTestData.tricky())
    }

    @Test
    @Config(qualifiers = "hi")
    fun hindi() {
        assertSameBytes("hi", ExportTestData.tricky())
    }

    @Test
    @Config(qualifiers = "ja")
    fun japanese() {
        assertSameBytes("ja", ExportTestData.tricky())
    }

    @Test
    @Config(qualifiers = "en")
    fun exportFollowsTheChosenDateFormat() {
        Locale.setDefault(Locale.ENGLISH)
        DateTimeDisplaySettings.set(DateTimeFormat(DateFormatType.YEAR_MONTH_DAY_DASH, TimeFormatType.TWELVE_HOUR))

        val csv = CsvExportStrategy(context, ExportTestData.fixedClock).export(null, ExportTestData.many(3)).bytes().decodeToString()

        assertTrue(Regex("\"\\d{4}-\\d{2}-\\d{2}\"").containsMatchIn(csv), "No yyyy-MM-dd date in:\n$csv")
        assertTrue(Regex("\"\\d{2}:\\d{2} (AM|PM)\"").containsMatchIn(csv), "No 12-hour time in:\n$csv")
    }
}
