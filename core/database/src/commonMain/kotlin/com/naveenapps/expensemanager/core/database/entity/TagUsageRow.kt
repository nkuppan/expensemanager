package com.naveenapps.expensemanager.core.database.entity

import androidx.room3.ColumnInfo

/** How many transactions have a tag, as returned by TagDao.getUsage. Unused tags have no row. */
data class TagUsageRow(
    @ColumnInfo(name = "tag_id")
    val tagId: String,
    @ColumnInfo(name = "transaction_count")
    val transactionCount: Int,
)
