package com.naveenapps.expensemanager.core.domain.usecase.tag

import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.repository.TagRepository
import kotlinx.coroutines.flow.Flow

/** Every tag, by name. */
class GetTagsUseCase(
    private val tagRepository: TagRepository,
) {
    operator fun invoke(): Flow<List<Tag>> = tagRepository.getTags()
}
