package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.Resource
import kotlinx.coroutines.flow.Flow

/** Remembers the first-open choice so the Add screen can guide AI and manual users differently. */
interface AiEntryModeRepository {
    fun entryMode(): Flow<String?>
    suspend fun setEntryMode(mode: String): Resource<Boolean>
}
