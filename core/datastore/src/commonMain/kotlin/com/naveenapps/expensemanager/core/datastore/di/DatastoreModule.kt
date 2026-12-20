package com.naveenapps.expensemanager.core.datastore.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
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
import com.naveenapps.expensemanager.core.datastore.OnboardingDataStore
import com.naveenapps.expensemanager.core.datastore.ReminderTimeDataStore
import com.naveenapps.expensemanager.core.datastore.SettingsDataStore
import com.naveenapps.expensemanager.core.datastore.ThemeDataStore
import com.naveenapps.expensemanager.core.datastore.TransactionListFilterDataStore
import org.koin.core.module.Module
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * The DataStore files by role (OpenSpec change wire-koin-for-ios, design D3). Stores always ask
 * for one of these, never for a `DataStore<Preferences>` by type: two unnamed definitions of that
 * type silently replaced each other before.
 */
val AppStore: Qualifier = named("AppStore")
val SettingsStore: Qualifier = named("SettingsStore")
val DeviceLocalStore: Qualifier = named("DeviceLocalStore")

/** `expense_manager_settings.preferences_pb`: every setting except the device-local ones (backed up). */
const val SETTINGS_FILE_NAME = "expense_manager_settings"

/** The settings files of this platform: [SettingsStore] and [DeviceLocalStore]. */
internal expect val platformDatastoreModule: Module

val DatastoreModule = module {
    includes(platformDatastoreModule)

    // Since 1.3.7 every app store has written to the settings file (an unnamed DataStore in
    // CoreSettingsModule replaced this module's), and users' settings are there. StoreFilesTest
    // pins it; expense_manager_app_data_store isn't written any more.
    single<DataStore<Preferences>>(AppStore) { get(SettingsStore) }

    single { ThemeDataStore(get(AppStore)) }
    single { LocaleDataStore(get(AppStore)) }
    single { CurrencyDataStore(get(AppStore)) }
    single { ReminderTimeDataStore(get(AppStore)) }
    single { SettingsDataStore(get(AppStore)) }
    single { OnboardingDataStore(get(AppStore)) }
    single { DateRangeDataStore(get(AppStore)) }
    single { FeedbackDataStore(get(AppStore)) }
    single { TransactionListFilterDataStore(get(AppStore)) }
    // A user setting: the AI opt-in survives backup/restore with the rest of Settings.
    single { AiConsentDataStore(get(AppStore)) }
    single { AiEntryModeDataStore(get(AppStore)) }
    single { AiGuideDataStore(get(AppStore)) }
    // Not backed up: per-device state, and folder access doesn't carry over to another phone.
    single { DeviceLocalDataStore(get(DeviceLocalStore)) }
    single { AutoBackupDataStore(get(DeviceLocalStore)) }
    single { AiSessionDataStore(get(DeviceLocalStore)) }
}
