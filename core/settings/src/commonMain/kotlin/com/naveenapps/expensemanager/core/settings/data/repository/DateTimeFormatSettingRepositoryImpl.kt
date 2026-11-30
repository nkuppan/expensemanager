package com.naveenapps.expensemanager.core.settings.data.repository

import com.naveenapps.expensemanager.core.settings.data.datastore.DateTimeFormatSettingsDatastore
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import com.naveenapps.expensemanager.core.settings.domain.repository.DateTimeFormatSettingRepository
import kotlinx.coroutines.flow.Flow

class DateTimeFormatSettingRepositoryImpl(
    private val datastore: DateTimeFormatSettingsDatastore,
) : DateTimeFormatSettingRepository {

    override fun getDateTimeFormat(): Flow<DateTimeFormat> = datastore.getDateTimeFormat()

    override suspend fun saveDateFormat(type: DateFormatType) {
        datastore.setDateFormat(type)
    }

    override suspend fun saveTimeFormat(type: TimeFormatType) {
        datastore.setTimeFormat(type)
    }
}
