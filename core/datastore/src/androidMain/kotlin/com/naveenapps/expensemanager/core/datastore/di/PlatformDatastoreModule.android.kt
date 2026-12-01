package com.naveenapps.expensemanager.core.datastore.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.naveenapps.expensemanager.core.datastore.DeviceLocalDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

// files/datastore/<name>.preferences_pb, as always (see the backup rules in :app). One delegate
// per file: DataStore allows one instance per file in a process.
private val Context.settingsDataStore by preferencesDataStore(SETTINGS_FILE_NAME)

// Not backed up (see DeviceLocalDataStore).
private val Context.deviceLocalDataStore by preferencesDataStore(DeviceLocalDataStore.FILE_NAME)

internal actual val platformDatastoreModule: Module = module {
    single(SettingsStore) { androidContext().settingsDataStore }
    single(DeviceLocalStore) { androidContext().deviceLocalDataStore }
}
