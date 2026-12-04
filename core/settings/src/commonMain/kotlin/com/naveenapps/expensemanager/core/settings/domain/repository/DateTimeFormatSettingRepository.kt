package com.naveenapps.expensemanager.core.settings.domain.repository

import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.DateTimeFormat
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType
import kotlinx.coroutines.flow.Flow

interface DateTimeFormatSettingRepository {

    fun getDateTimeFormat(): Flow<DateTimeFormat>

    suspend fun saveDateFormat(type: DateFormatType)

    suspend fun saveTimeFormat(type: TimeFormatType)
}
