package com.naveenapps.expensemanager.core.domain.usecase.tag

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.toTagName
import com.naveenapps.expensemanager.core.repository.TagRepository

/** Renames a tag everywhere it's used. `Success(false)`: another tag already has that name. */
class RenameTagUseCase(
    private val tagRepository: TagRepository,
) {
    suspend operator fun invoke(id: String, name: String): Resource<Boolean> {
        val tagName = name.toTagName()
        if (tagName.isEmpty()) return Resource.Error(IllegalArgumentException("Tag name is blank"))
        return tagRepository.renameTag(id, tagName)
    }
}
