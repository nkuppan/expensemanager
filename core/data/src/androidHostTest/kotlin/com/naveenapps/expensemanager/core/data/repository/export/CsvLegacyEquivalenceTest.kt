package com.naveenapps.expensemanager.core.data.repository.export

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.naveenapps.expensemanager.core.data.repository.export.legacy.LegacyCsvExportStrategy
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Transaction
import java.io.File
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.After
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

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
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
}
