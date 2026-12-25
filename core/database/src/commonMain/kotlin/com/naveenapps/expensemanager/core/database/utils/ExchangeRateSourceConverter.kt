package com.naveenapps.expensemanager.core.database.utils

import androidx.room3.ColumnTypeConverter
import com.naveenapps.expensemanager.core.model.ExchangeRateSource

object ExchangeRateSourceConverter {

    @ColumnTypeConverter
    fun ordinalToExchangeRateSource(value: Int?): ExchangeRateSource? = value?.let { ExchangeRateSource.entries[value] }

    @ColumnTypeConverter
    fun exchangeRateSourceToOrdinal(source: ExchangeRateSource?): Int? = source?.ordinal
}
