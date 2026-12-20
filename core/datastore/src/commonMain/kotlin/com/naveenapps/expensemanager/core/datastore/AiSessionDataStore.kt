package com.naveenapps.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Anonymous install identity and short-lived gateway token. Bound to DeviceLocalStore
 * (expense_manager_device_local), which is never backed up and never leaves the device.
 * The AI provider's credentials are NOT stored here — only a token minted by our gateway.
 */
class AiSessionDataStore(private val dataStore: DataStore<Preferences>) {

    fun installId(): Flow<String?> = dataStore.data.map { it[INSTALL_ID] }

    fun token(): Flow<String?> = dataStore.data.map { it[TOKEN] }

    suspend fun setInstallId(id: String) = dataStore.edit { it[INSTALL_ID] = id }

    suspend fun setToken(token: String) = dataStore.edit { it[TOKEN] = token }

    suspend fun clearToken() = dataStore.edit { it.remove(TOKEN) }

    suspend fun clear() = dataStore.edit { preferences ->
        preferences.remove(INSTALL_ID)
        preferences.remove(TOKEN)
    }

    private companion object {
        val INSTALL_ID = stringPreferencesKey("ai_install_id")
        val TOKEN = stringPreferencesKey("ai_gateway_token")
    }
}
