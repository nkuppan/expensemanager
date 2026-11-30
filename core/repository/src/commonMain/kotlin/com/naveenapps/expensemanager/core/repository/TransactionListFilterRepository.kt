package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.AmountRange
import com.naveenapps.expensemanager.core.model.Resource
import kotlinx.coroutines.flow.Flow

/** Filters for the transaction list only; they don't change Home, Analysis, budgets or the widget. */
interface TransactionListFilterRepository {

    /** The saved amount range; [AmountRange.NONE] until the user sets one. */
    fun getAmountRange(): Flow<AmountRange>

    suspend fun setAmountRange(range: AmountRange): Resource<Boolean>
}
