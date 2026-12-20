package com.naveenapps.expensemanager.initializer

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.datastore.AiConsentDataStore
import com.naveenapps.expensemanager.core.datastore.AiEntryModeDataStore
import com.naveenapps.expensemanager.core.datastore.AiGuideDataStore
import com.naveenapps.expensemanager.core.datastore.AiSessionDataStore
import com.naveenapps.expensemanager.core.datastore.AutoBackupDataStore
import com.naveenapps.expensemanager.core.datastore.CurrencyDataStore
import com.naveenapps.expensemanager.core.datastore.DateRangeDataStore
import com.naveenapps.expensemanager.core.datastore.DeviceLocalDataStore
import com.naveenapps.expensemanager.core.datastore.FeedbackDataStore
import com.naveenapps.expensemanager.core.datastore.LocaleDataStore
import com.naveenapps.expensemanager.core.datastore.ReminderTimeDataStore
import com.naveenapps.expensemanager.core.datastore.SettingsDataStore
import com.naveenapps.expensemanager.core.datastore.ThemeDataStore
import com.naveenapps.expensemanager.core.datastore.TransactionListFilterDataStore
import com.naveenapps.expensemanager.core.settings.data.datastore.DateTimeFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.data.datastore.NumberFormatSettingsDatastore
import java.io.File
import kotlin.reflect.KClass
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pins which DataStore file every store writes to with the app's real Koin modules (OpenSpec
 * change wire-koin-for-ios, design D1). Users' settings live in these files, so this mapping must
 * never change by accident: a Koin refactor that moves a store to another file fails here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class StoreFilesTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun stop() {
        stopKoin()
    }

    @Test
    fun everyStoreWritesToItsFile() {
        val koin = startKoin {
            androidContext(context)
            modules(appKoinModules)
        }.koin

        val actual = STORES.associate { type ->
            val store: Any = koin.get(type)
            val marker = "store_files_test_${type.simpleName}"
            runBlocking { dataStoreOf(store).edit { it[booleanPreferencesKey(marker)] = true } }
            type.simpleName!! to filesContaining(marker)
        }

        // Printed so the mapping can be read from the test report when it changes.
        println("STORE_FILES $actual")
        assertThat(actual).containsExactlyEntriesIn(EXPECTED)
    }

    /** The store's private DataStore (every store wraps exactly one). */
    @Suppress("UNCHECKED_CAST")
    private fun dataStoreOf(store: Any): DataStore<Preferences> {
        val field = store.javaClass.declaredFields.single { DataStore::class.java.isAssignableFrom(it.type) }
        field.isAccessible = true
        return field.get(store) as DataStore<Preferences>
    }

    private fun filesContaining(marker: String): String {
        val markerBytes = marker.toByteArray()
        val files = File(context.filesDir, "datastore").listFiles().orEmpty()
            .filter { it.readBytes().containsSequence(markerBytes) }
            .map { it.name.removeSuffix(".preferences_pb") }
            .sorted()
        return files.joinToString(",")
    }

    private fun ByteArray.containsSequence(part: ByteArray): Boolean = (0..size - part.size).any { start -> part.indices.all { this[start + it] == part[it] } }

    private companion object {
        val STORES: List<KClass<*>> = listOf(
            AiConsentDataStore::class,
            AiEntryModeDataStore::class,
            AiGuideDataStore::class,
            AiSessionDataStore::class,
            ThemeDataStore::class,
            LocaleDataStore::class,
            CurrencyDataStore::class,
            ReminderTimeDataStore::class,
            SettingsDataStore::class,
            DateRangeDataStore::class,
            FeedbackDataStore::class,
            TransactionListFilterDataStore::class,
            DeviceLocalDataStore::class,
            AutoBackupDataStore::class,
            NumberFormatSettingsDatastore::class,
            DateTimeFormatSettingsDatastore::class,
        )

        // Recorded 1 Dec 2026 with the modules as they were before the split. Since 1.3.7 the
        // unnamed DataStore in CoreSettingsModule has overridden DatastoreModule's, so every app
        // store writes to expense_manager_settings; expense_manager_app_data_store is no longer
        // written. Users' settings are in these files: keep this mapping.
        private const val SETTINGS = "expense_manager_settings"
        private const val DEVICE_LOCAL = "expense_manager_device_local"
        val EXPECTED: Map<String, String> = mapOf(
            "AiConsentDataStore" to SETTINGS,
            "AiEntryModeDataStore" to SETTINGS,
            "AiGuideDataStore" to SETTINGS,
            "AiSessionDataStore" to DEVICE_LOCAL,
            "ThemeDataStore" to SETTINGS,
            "LocaleDataStore" to SETTINGS,
            "CurrencyDataStore" to SETTINGS,
            "ReminderTimeDataStore" to SETTINGS,
            "SettingsDataStore" to SETTINGS,
            "DateRangeDataStore" to SETTINGS,
            "FeedbackDataStore" to SETTINGS,
            "TransactionListFilterDataStore" to SETTINGS,
            "DeviceLocalDataStore" to DEVICE_LOCAL,
            "AutoBackupDataStore" to DEVICE_LOCAL,
            "NumberFormatSettingsDatastore" to SETTINGS,
            "DateTimeFormatSettingsDatastore" to SETTINGS,
        )
    }
}
