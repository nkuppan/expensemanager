package com.naveenapps.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The user's preferred way of adding a transaction, chosen once from the first-open guide.
 * Bound to AppStore (the backed-up settings file): the choice follows the user, not the device.
 * Null means "never asked" — the guide is shown once, then this is always AI or MANUAL.
 */
class AiEntryModeDataStore(private val dataStore: DataStore<Preferences>) {

    fun entryMode(): Flow<String?> = dataStore.data.map { it[ENTRY_MODE] }

    suspend fun setEntryMode(mode: String) = dataStore.edit { it[ENTRY_MODE] = mode }

    private companion object {
        val ENTRY_MODE = stringPreferencesKey("ai_entry_mode")
    }
}
