package com.naveenapps.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.naveenapps.expensemanager.core.model.ai.AiConsentState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Versioned, revocable opt-in to transmitting financial data. Bound to AppStore
 * (expense_manager_settings) so it is part of the user's backed-up settings.
 *
 * Never rename a key or change its type: stored settings must keep reading.
 */
class AiConsentDataStore(private val dataStore: DataStore<Preferences>) {

    fun state(): Flow<AiConsentState> = dataStore.data.map { preferences ->
        AiConsentState(
            granted = preferences[CONSENT_GRANTED] ?: false,
            version = preferences[CONSENT_VERSION] ?: 0,
            updatedAt = preferences[CONSENT_UPDATED_AT] ?: 0L,
        )
    }

    suspend fun setConsent(granted: Boolean, updatedAt: Long) = dataStore.edit { preferences ->
        preferences[CONSENT_GRANTED] = granted
        preferences[CONSENT_VERSION] = AiConsentState.CURRENT_CONSENT_VERSION
        preferences[CONSENT_UPDATED_AT] = updatedAt
    }

    suspend fun clear() = dataStore.edit { preferences ->
        preferences.remove(CONSENT_GRANTED)
        preferences.remove(CONSENT_VERSION)
        preferences.remove(CONSENT_UPDATED_AT)
    }

    private companion object {
        val CONSENT_GRANTED = booleanPreferencesKey("ai_consent_granted")
        val CONSENT_VERSION = intPreferencesKey("ai_consent_version")
        val CONSENT_UPDATED_AT = longPreferencesKey("ai_consent_updated_at")
    }
}
