package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.time.Instant

/**
 * A cached, structured gateway response. Only the gateway's typed JSON is stored; the app never
 * derives money values from LLM text. Rows expire by [expiresOn] and are wiped when the user
 * revokes AI consent, so no stale AI data survives an opt-out.
 */
@Entity(
    tableName = "ai_cache",
    indices = [Index(value = ["expires_on"])],
)
data class AiCacheEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "key")
    val key: String,
    @ColumnInfo(name = "payload")
    val payload: String,
    @ColumnInfo(name = "locale")
    val locale: String?,
    @ColumnInfo(name = "created_on")
    val createdOn: Instant,
    @ColumnInfo(name = "expires_on")
    val expiresOn: Instant,
    @ColumnInfo(name = "schema_version")
    val schemaVersion: Int,
)
