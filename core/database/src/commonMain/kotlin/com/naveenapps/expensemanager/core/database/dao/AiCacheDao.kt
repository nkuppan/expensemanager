package com.naveenapps.expensemanager.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.naveenapps.expensemanager.core.database.entity.AiCacheEntity

@Dao
abstract class AiCacheDao {

    @Query("SELECT * FROM ai_cache WHERE `key` = :key")
    abstract suspend fun find(key: String): AiCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(entity: AiCacheEntity)

    @Query("DELETE FROM ai_cache WHERE expires_on <= :now")
    abstract suspend fun deleteExpired(now: Long)

    @Query("DELETE FROM ai_cache")
    abstract suspend fun clearAll()
}
