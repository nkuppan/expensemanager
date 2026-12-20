package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.AiEntryModeDataStore
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.AiEntryModeRepository
import kotlinx.coroutines.flow.Flow

class AiEntryModeRepositoryImpl(
    private val dataStore: AiEntryModeDataStore,
) : AiEntryModeRepository {

    override fun entryMode(): Flow<String?> = dataStore.entryMode()

    override suspend fun setEntryMode(mode: String): Resource<Boolean> = try {
        dataStore.setEntryMode(mode)
        Resource.Success(true)
    } catch (exception: Exception) {
        Resource.Error(exception)
    }
}
