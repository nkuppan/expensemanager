package com.naveenapps.expensemanager.core.domain.usecase.settings.filter.tag

import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.repository.TagRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * The tags the user is filtering by. A saved tag that has been deleted since is left out: otherwise
 * the filter would hide every transaction with no chip on screen to remove.
 */
class GetSelectedTagsUseCase(
    private val settingsRepository: SettingsRepository,
    private val tagRepository: TagRepository,
) {

    operator fun invoke(): Flow<List<Tag>> = combine(
        settingsRepository.getTags(),
        tagRepository.getTags(),
    ) { selectedIds, tags ->
        tags.filter { it.id in selectedIds.orEmpty() }
    }.distinctUntilChanged()
}
