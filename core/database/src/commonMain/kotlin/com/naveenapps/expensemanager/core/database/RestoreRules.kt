package com.naveenapps.expensemanager.core.database

/**
 * What a restored database must have, on every platform (Android's `PendingDatabaseRestore`, iOS's
 * `IosDatabaseRestore`; OpenSpec change add-ios-backup-and-restore).
 */
object RestoreRules {
    /** The oldest schema the migrations can bring up to date. */
    const val OLDEST_RESTORABLE_VERSION = 1

    /** Tables every known schema version has (version 1 may lack `account`; see MIGRATION_1_2). */
    val REQUIRED_TABLES: Set<String> = setOf("category", "transaction")
}
