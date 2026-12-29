package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.TagUsage
import kotlinx.coroutines.flow.Flow

/** The user's transaction tags. A transaction's own tags are saved with it ([TransactionRepository]). */
interface TagRepository {

    /** Every tag, by name. */
    fun getTags(): Flow<List<Tag>>

    /** Every tag with its number of transactions, by name. */
    fun getTagUsage(): Flow<List<TagUsage>>

    /** Adds [tag], or returns the one that already has its name (ignoring case). */
    suspend fun addTag(tag: Tag): Resource<Tag>

    /** False when another tag already has [name] (ignoring case) or the tag is gone. */
    suspend fun renameTag(id: String, name: String): Resource<Boolean>

    /** Deletes the tag and takes it off its transactions, which stay. */
    suspend fun deleteTag(id: String): Resource<Boolean>
}
