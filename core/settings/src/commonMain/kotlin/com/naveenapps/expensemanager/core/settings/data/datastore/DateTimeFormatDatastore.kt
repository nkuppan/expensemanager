package com.naveenapps.expensemanager.core.settings.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The date and time format settings, in the same file as the number format (backed up). */
class DateTimeFormatSettingsDatastore(
    private val dataStore: DataStore<Preferences>,
) {
    fun getDateTimeFormat(): Flow<DateTimeFormat> = dataStore.data.map { preferences ->
        DateTimeFormat(
            date = DateFormatType.fromStored(preferences[KEY_DATE_FORMAT]),
            time = TimeFormatType.fromStored(preferences[KEY_TIME_FORMAT]),
        )
    }

    suspend fun setDateFormat(type: DateFormatType) = dataStore.edit { preferences ->
        preferences[KEY_DATE_FORMAT] = type.name
    }

    suspend fun setTimeFormat(type: TimeFormatType) = dataStore.edit { preferences ->
        preferences[KEY_TIME_FORMAT] = type.name
    }

    companion object {
        private val KEY_DATE_FORMAT = stringPreferencesKey("date_format_type")
        private val KEY_TIME_FORMAT = stringPreferencesKey("time_format_type")
    }
}
