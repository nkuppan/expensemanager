package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.repository.AiEntryModeRepository
import kotlinx.coroutines.flow.Flow

/** Null means the first-open guide has never been answered. */
class GetAiEntryModeUseCase(private val repository: AiEntryModeRepository) {
    operator fun invoke(): Flow<String?> = repository.entryMode()
}

class SetAiEntryModeUseCase(private val repository: AiEntryModeRepository) {
    suspend operator fun invoke(mode: String) = repository.setEntryMode(mode)
}
