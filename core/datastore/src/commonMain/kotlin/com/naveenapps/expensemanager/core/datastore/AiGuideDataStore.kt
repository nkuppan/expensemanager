package com.naveenapps.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Remembers that the in-app feature tour has been shown, so it never nags. */
class AiGuideDataStore(private val dataStore: DataStore<Preferences>) {

    fun isCompleted(): Flow<Boolean> = dataStore.data.map { it[GUIDE_COMPLETED] ?: false }

    suspend fun setCompleted() = dataStore.edit { it[GUIDE_COMPLETED] = true }

    private companion object {
        val GUIDE_COMPLETED = booleanPreferencesKey("ai_guide_completed")
    }
}
