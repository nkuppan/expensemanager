package com.naveenapps.expensemanager.core.datastore.di

import com.naveenapps.expensemanager.core.datastore.DeviceLocalDataStore
import com.naveenapps.expensemanager.core.datastore.createDataStore
import com.naveenapps.expensemanager.core.datastore.defaultDataStoreDirectory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Koin property with the folder for the settings files; tests set it to a temporary folder.
 * Default: Application Support/datastore.
 */
const val DATASTORE_DIRECTORY_PROPERTY = "dataStoreDirectory"

/**
 * The scope the settings files run in. Cancelling it (and waiting for it) releases the files, so
 * a stopped graph can be started again in the same process (SharedApp.stop, tests).
 */
val DataStoreScope: Qualifier = named("DataStoreScope")

internal actual val platformDatastoreModule: Module = module {
    single<CoroutineScope>(DataStoreScope) { CoroutineScope(Dispatchers.IO + SupervisorJob()) }
    single(SettingsStore) {
        createDataStore(
            fileName = SETTINGS_FILE_NAME,
            directory = getPropertyOrNull(DATASTORE_DIRECTORY_PROPERTY) ?: defaultDataStoreDirectory(),
            scope = get(DataStoreScope),
        )
    }
    single(DeviceLocalStore) {
        // In its own folder, kept out of iCloud backup like Android's backup rules keep it out
        // (OpenSpec change add-ios-app): <datastore>/device-local/expense_manager_device_local.
        createDataStore(
            fileName = DeviceLocalDataStore.FILE_NAME,
            directory = deviceLocalDirectory(getPropertyOrNull(DATASTORE_DIRECTORY_PROPERTY) ?: defaultDataStoreDirectory()),
            scope = get(DataStoreScope),
            excludeFromBackup = true,
        )
    }
}

/** The device-local settings file's folder inside the settings folder [directory]. */
fun deviceLocalDirectory(directory: String): String = "$directory/device-local"
