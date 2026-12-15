package com.naveenapps.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.naveenapps.expensemanager.core.model.AmountRange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Filters that belong to the transaction list only (not the shared filter used by Home, Analysis,
 * budgets and the widget). An amount bound that isn't set is simply absent.
 */
class TransactionListFilterDataStore(private val dataStore: DataStore<Preferences>) {

    fun getAmountRange(): Flow<AmountRange> = dataStore.data.map { preferences ->
        AmountRange(
            minMilli = preferences[KEY_MIN_AMOUNT_MILLI],
            maxMilli = preferences[KEY_MAX_AMOUNT_MILLI],
        )
    }

    suspend fun setAmountRange(range: AmountRange) = dataStore.edit { preferences ->
        range.minMilli?.let { preferences[KEY_MIN_AMOUNT_MILLI] = it } ?: preferences.remove(KEY_MIN_AMOUNT_MILLI)
        range.maxMilli?.let { preferences[KEY_MAX_AMOUNT_MILLI] = it } ?: preferences.remove(KEY_MAX_AMOUNT_MILLI)
    }

    companion object {
        private val KEY_MIN_AMOUNT_MILLI = longPreferencesKey("transaction_list_min_amount_milli")
        private val KEY_MAX_AMOUNT_MILLI = longPreferencesKey("transaction_list_max_amount_milli")
    }
}
