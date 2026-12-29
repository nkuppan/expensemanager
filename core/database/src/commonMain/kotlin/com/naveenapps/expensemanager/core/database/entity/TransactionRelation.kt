package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.Embedded
import androidx.room3.Junction
import androidx.room3.Relation

data class TransactionRelation(
    @Embedded val transactionEntity: TransactionEntity,
    @Relation(
        parentColumns = ["category_id"],
        entityColumns = ["id"],
    )
    val categoryEntity: CategoryEntity?,
    @Relation(
        parentColumns = ["from_account_id"],
        entityColumns = ["id"],
    )
    val fromAccountEntity: AccountEntity?,
    @Relation(
        parentColumns = ["to_account_id"],
        entityColumns = ["id"],
    )
    val toAccountEntity: AccountEntity?,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["transaction_id"],
    )
    val attachmentEntities: List<TransactionAttachmentEntity>,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["id"],
        associateBy = Junction(
            value = TransactionTagEntity::class,
            parentColumns = ["transaction_id"],
            entityColumns = ["tag_id"],
        ),
    )
    val tagEntities: List<TagEntity>,
)
