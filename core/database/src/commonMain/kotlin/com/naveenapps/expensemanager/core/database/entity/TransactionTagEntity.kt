package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

/**
 * One tag on one transaction. Deleting either side deletes only the link: a deleted tag leaves its
 * transactions as they are. The pair is the key, so a transaction can't have the same tag twice.
 */
@Entity(
    tableName = "transaction_tag",
    primaryKeys = ["transaction_id", "tag_id"],
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("transaction_id"),
            onUpdate = ForeignKey.NO_ACTION,
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("tag_id"),
            onUpdate = ForeignKey.NO_ACTION,
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["transaction_id"]),
        Index(value = ["tag_id"]),
    ],
)
data class TransactionTagEntity(
    @ColumnInfo(name = "transaction_id")
    val transactionId: String,
    @ColumnInfo(name = "tag_id")
    val tagId: String,
)
