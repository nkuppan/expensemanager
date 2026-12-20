package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.AiGuideDataStore
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.AiGuideRepository
import kotlinx.coroutines.flow.Flow

class AiGuideRepositoryImpl(
    private val dataStore: AiGuideDataStore,
) : AiGuideRepository {

    override fun isCompleted(): Flow<Boolean> = dataStore.isCompleted()

    override suspend fun markCompleted(): Resource<Boolean> = try {
        dataStore.setCompleted()
        Resource.Success(true)
    } catch (exception: Exception) {
        Resource.Error(exception)
    }
}
