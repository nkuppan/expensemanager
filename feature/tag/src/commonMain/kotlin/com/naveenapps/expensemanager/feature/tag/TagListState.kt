package com.naveenapps.expensemanager.feature.tag

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.TagUsage

@Stable
data class TagListState(
    val tags: List<TagUsage> = emptyList(),
    /** True until the first list arrives, so the empty state doesn't flash on open. */
    val isLoading: Boolean = true,
    /** The add / rename sheet while it's open; null when closed. */
    val editor: TagEditor? = null,
    /** The tag waiting for the delete confirmation. */
    val deleting: Tag? = null,
)

/** What's typed in the add / rename sheet. [tag] is the one being renamed; null adds a new tag. */
data class TagEditor(
    val tag: Tag? = null,
    val name: String = "",
    /** Another tag already has this name. */
    val isNameTaken: Boolean = false,
    val canSave: Boolean = false,
)
