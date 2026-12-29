package com.naveenapps.expensemanager.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.naveenapps.expensemanager.core.database.entity.TagEntity
import com.naveenapps.expensemanager.core.database.entity.TagUsageRow
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

/**
 * The user's tags. Links to transactions are written by [TransactionDao], together with the
 * transaction. Names are compared in Kotlin, not with NOCASE, which ignores case for ASCII only.
 */
@Dao
interface TagDao {

    @Query("SELECT * FROM tag ORDER BY name COLLATE NOCASE ASC")
    fun getTags(): Flow<List<TagEntity>>

    @Query("SELECT tag_id, COUNT(*) AS transaction_count FROM transaction_tag GROUP BY tag_id")
    fun getUsage(): Flow<List<TagUsageRow>>

    @Query("SELECT * FROM tag")
    suspend fun getTagsOnce(): List<TagEntity>

    // ABORT, not REPLACE: replacing a tag's row would cascade and take it off every transaction.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRow(tag: TagEntity)

    @Query("UPDATE tag SET name = :name, updated_on = :updatedOn WHERE id = :id")
    suspend fun updateName(id: String, name: String, updatedOn: Instant): Int

    @Query("DELETE FROM tag WHERE id = :id")
    suspend fun deleteById(id: String): Int

    /** Adds [tag], or returns the tag that already has its name (ignoring case). */
    @Transaction
    suspend fun insertOrFind(tag: TagEntity): TagEntity {
        val existing = getTagsOnce().firstOrNull { it.name.equals(tag.name, ignoreCase = true) }
        if (existing != null) return existing
        insertRow(tag)
        return tag
    }

    /** False when another tag has [name] (ignoring case) or the tag no longer exists. */
    @Transaction
    suspend fun rename(id: String, name: String, updatedOn: Instant): Boolean {
        if (getTagsOnce().any { it.id != id && it.name.equals(name, ignoreCase = true) }) return false
        return updateName(id, name, updatedOn) > 0
    }
}
