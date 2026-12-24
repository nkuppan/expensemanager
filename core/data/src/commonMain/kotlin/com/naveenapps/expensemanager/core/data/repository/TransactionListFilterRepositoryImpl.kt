package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.TransactionListFilterDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.AmountRange
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.TransactionListFilterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TransactionListFilterRepositoryImpl(
    private val dataStore: TransactionListFilterDataStore,
    private val dispatchers: AppCoroutineDispatchers,
) : TransactionListFilterRepository {

    override fun getAmountRange(): Flow<AmountRange> = dataStore.getAmountRange()

    override suspend fun setAmountRange(range: AmountRange): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAmountRange(range)
        return@withContext Resource.Success(true)
    }
}
