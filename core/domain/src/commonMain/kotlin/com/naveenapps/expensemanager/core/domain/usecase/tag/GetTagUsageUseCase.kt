package com.naveenapps.expensemanager.core.domain.usecase.tag

import com.naveenapps.expensemanager.core.model.TagUsage
import com.naveenapps.expensemanager.core.repository.TagRepository
import kotlinx.coroutines.flow.Flow

/** Every tag with its number of transactions, by name. */
class GetTagUsageUseCase(
    private val tagRepository: TagRepository,
) {
    operator fun invoke(): Flow<List<TagUsage>> = tagRepository.getTagUsage()
}
