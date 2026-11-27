package com.naveenapps.expensemanager.core.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import com.naveenapps.expensemanager.core.settings.data.datastore.NumberFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.domain.model.NumberFormatType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath

/** A path to a `.preferences_pb` file in a new, empty temporary folder (one per call). */
expect fun newTempDataStorePath(): String

/**
 * The number format setting in a real file-backed DataStore, on the JVM and the iOS simulator
 * (OpenSpec change make-core-settings-multiplatform, spec "Number format setting is stored
 * unchanged"): same key, same int values (the enum's ordinal).
 */
class StoreRoundTripTest {

    private fun TestScope.testDataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
        scope = backgroundScope,
        produceFile = { newTempDataStorePath().toPath() },
    )

    @Test
    fun anEmptyFileReadsWithoutAnySeparator() = runTest {
        val store = NumberFormatSettingsDatastore(testDataStore())

        assertEquals(NumberFormatType.WITHOUT_ANY_SEPARATOR, store.getNumberFormatType().first())
    }

    @Test
    fun eachTypeReadsBackAndIsStoredAsItsOrdinal() = runTest {
        val dataStore = testDataStore()
        val store = NumberFormatSettingsDatastore(dataStore)

        NumberFormatType.entries.forEach { type ->
            store.setNumberFormatType(type)

            assertEquals(type, store.getNumberFormatType().first())
            assertEquals(type.ordinal, dataStore.data.first()[intPreferencesKey("number_format_type")])
        }
    }
}
