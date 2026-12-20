package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.repository.AiGuideRepository
import kotlinx.coroutines.flow.Flow

class GetAiGuideStatusUseCase(private val repository: AiGuideRepository) {
    operator fun invoke(): Flow<Boolean> = repository.isCompleted()
}

class SetAiGuideCompletedUseCase(private val repository: AiGuideRepository) {
    suspend operator fun invoke() = repository.markCompleted()
}
