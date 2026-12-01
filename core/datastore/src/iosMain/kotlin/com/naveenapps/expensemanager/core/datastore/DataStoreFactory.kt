package com.naveenapps.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * The iOS settings file `<Application Support>/datastore/<fileName>.preferences_pb`, the
 * counterpart of Android's `Context.preferencesDataStore(fileName)` (files/datastore/). Application
 * Support, not Documents: app data the user shouldn't see in the Files app. DataStore needs one
 * instance per file, so call this once per file and keep the result (the Koin graph does); the
 * file is released when [scope] is cancelled and completed.
 */
@OptIn(ExperimentalForeignApi::class)
fun createDataStore(
    fileName: String,
    directory: String = defaultDataStoreDirectory(),
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<Preferences> {
    NSFileManager.defaultManager.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
    return PreferenceDataStoreFactory.createWithPath(
        scope = scope,
        produceFile = { "$directory/$fileName.preferences_pb".toPath() },
    )
}

/** `<Application Support>/datastore`. */
@OptIn(ExperimentalForeignApi::class)
fun defaultDataStoreDirectory(): String {
    val supportDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(supportDirectory?.path) { "No Application Support directory" } + "/datastore"
}
