package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.AiConsentDataStore
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.ai.AiConsentState
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow

class AiConsentRepositoryImpl(
    private val dataStore: AiConsentDataStore,
) : AiConsentRepository {

    override fun consentState(): Flow<AiConsentState> = dataStore.state()

    override suspend fun setConsent(granted: Boolean): Resource<Boolean> = try {
        dataStore.setConsent(granted, Clock.System.now().toEpochMilliseconds())
        Resource.Success(true)
    } catch (exception: Exception) {
        Resource.Error(exception)
    }

    override suspend fun clearConsent(): Resource<Boolean> = try {
        dataStore.clear()
        Resource.Success(true)
    } catch (exception: Exception) {
        Resource.Error(exception)
    }
}
