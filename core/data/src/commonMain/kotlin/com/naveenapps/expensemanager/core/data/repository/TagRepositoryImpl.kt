package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.data.mappers.toDomainModel
import com.naveenapps.expensemanager.core.data.mappers.toEntityModel
import com.naveenapps.expensemanager.core.database.dao.TagDao
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.TagUsage
import com.naveenapps.expensemanager.core.repository.TagRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TagRepositoryImpl(
    private val tagDao: TagDao,
    private val dispatchers: AppCoroutineDispatchers,
) : TagRepository {

    override fun getTags(): Flow<List<Tag>> = tagDao.getTags().map { tags -> tags.map { it.toDomainModel() } }

    override fun getTagUsage(): Flow<List<TagUsage>> = combine(getTags(), tagDao.getUsage()) { tags, usage ->
        val counts = usage.associate { it.tagId to it.transactionCount }
        tags.map { TagUsage(tag = it, transactionCount = counts[it.id] ?: 0) }
    }

    override suspend fun addTag(tag: Tag): Resource<Tag> = withContext(dispatchers.io) {
        return@withContext try {
            Resource.Success(tagDao.insertOrFind(tag.toEntityModel()).toDomainModel())
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun renameTag(id: String, name: String): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            Resource.Success(tagDao.rename(id, name, Clock.System.now()))
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun deleteTag(id: String): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            Resource.Success(tagDao.deleteById(id) > 0)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }
}
