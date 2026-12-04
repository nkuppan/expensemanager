package com.naveenapps.expensemanager.core.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.naveenapps.expensemanager.core.settings.data.datastore.DateTimeFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath

/** The date and time format settings, stored by name in a real DataStore, on the JVM and iOS. */
class DateTimeFormatSettingTest {

    private fun TestScope.testDataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
        scope = backgroundScope,
        produceFile = { newTempDataStorePath().toPath() },
    )

    @Test
    fun nothingSavedReadsAsTheDefaults() = runTest {
        val store = DateTimeFormatSettingsDatastore(testDataStore())

        assertEquals(DateTimeFormat(DateFormatType.DAY_MONTH_YEAR_SLASH, TimeFormatType.TWELVE_HOUR), store.getDateTimeFormat().first())
    }

    @Test
    fun eachChoiceReadsBackAndIsStoredByName() = runTest {
        val dataStore = testDataStore()
        val store = DateTimeFormatSettingsDatastore(dataStore)

        DateFormatType.entries.forEach { type ->
            store.setDateFormat(type)
            assertEquals(type, store.getDateTimeFormat().first().date)
            assertEquals(type.name, dataStore.data.first()[stringPreferencesKey("date_format_type")])
        }
        TimeFormatType.entries.forEach { type ->
            store.setTimeFormat(type)
            assertEquals(type, store.getDateTimeFormat().first().time)
            assertEquals(type.name, dataStore.data.first()[stringPreferencesKey("time_format_type")])
        }
    }

    @Test
    fun anUnknownSavedNameFallsBackToTheDefault() {
        assertEquals(DateFormatType.DEFAULT, DateFormatType.fromStored("NOT_A_FORMAT"))
        assertEquals(TimeFormatType.DEFAULT, TimeFormatType.fromStored(null))
    }

    // Saved values are these names: renaming one would silently reset users' choice.
    @Test
    fun storedNamesNeverChange() {
        assertEquals(
            listOf(
                "DAY_MONTH_YEAR_SLASH",
                "MONTH_DAY_YEAR_SLASH",
                "YEAR_MONTH_DAY_DASH",
                "DAY_MONTH_YEAR_DOT",
                "DAY_SHORT_MONTH_YEAR",
                "SHORT_MONTH_DAY_YEAR",
                "LONG_MONTH_DAY_YEAR",
            ),
            DateFormatType.entries.map { it.name },
        )
        assertEquals(listOf("SYSTEM", "TWELVE_HOUR", "TWENTY_FOUR_HOUR"), TimeFormatType.entries.map { it.name })
    }
}
