package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.ai.AiConsentState
import kotlinx.coroutines.flow.Flow

/** Stores the user's explicit, versioned opt-in. Never defaults to granted. */
interface AiConsentRepository {
    fun consentState(): Flow<AiConsentState>
    suspend fun setConsent(granted: Boolean): Resource<Boolean>
    suspend fun clearConsent(): Resource<Boolean>
}
