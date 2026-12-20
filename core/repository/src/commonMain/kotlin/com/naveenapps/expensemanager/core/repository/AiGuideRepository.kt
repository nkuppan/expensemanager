package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.Resource
import kotlinx.coroutines.flow.Flow

interface AiGuideRepository {
    fun isCompleted(): Flow<Boolean>
    suspend fun markCompleted(): Resource<Boolean>
}
