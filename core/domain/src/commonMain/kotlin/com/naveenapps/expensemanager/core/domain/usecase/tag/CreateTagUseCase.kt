package com.naveenapps.expensemanager.core.domain.usecase.tag

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.toTagName
import com.naveenapps.expensemanager.core.repository.TagRepository
import kotlin.time.Clock
import kotlin.uuid.Uuid

/**
 * Creates a tag from what the user typed. A name that's already a tag (ignoring case) returns that
 * tag, so "goa trip" never becomes a second "Goa trip".
 */
class CreateTagUseCase(
    private val tagRepository: TagRepository,
) {
    suspend operator fun invoke(name: String): Resource<Tag> {
        val tagName = name.toTagName()
        if (tagName.isEmpty()) return Resource.Error(IllegalArgumentException("Tag name is blank"))
        val now = Clock.System.now()
        return tagRepository.addTag(
            Tag(id = Uuid.random().toString(), name = tagName, createdOn = now, updatedOn = now),
        )
    }
}
