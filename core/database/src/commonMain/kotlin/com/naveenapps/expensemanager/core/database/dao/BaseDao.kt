package com.naveenapps.expensemanager.core.database.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Update

@Dao
interface BaseDao<T> {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(value: T): Long

    @Update
    suspend fun update(value: T)

    @Update
    suspend fun updateAll(value: List<T>)

    @Delete
    suspend fun delete(value: T): Int
}
