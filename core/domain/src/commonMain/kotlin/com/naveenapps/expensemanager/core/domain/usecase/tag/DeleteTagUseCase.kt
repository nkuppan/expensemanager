package com.naveenapps.expensemanager.core.domain.usecase.tag

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.TagRepository

/** Deletes a tag and takes it off its transactions, which stay. */
class DeleteTagUseCase(
    private val tagRepository: TagRepository,
) {
    suspend operator fun invoke(id: String): Resource<Boolean> = tagRepository.deleteTag(id)
}
