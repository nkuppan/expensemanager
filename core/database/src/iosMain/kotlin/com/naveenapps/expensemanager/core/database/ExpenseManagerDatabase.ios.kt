package com.naveenapps.expensemanager.core.database

import androidx.room3.Room
import androidx.sqlite.driver.NativeSQLiteDriver
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * The iOS database, `<directory>/expense_manager_database.db`, by default under
 * `<Application Support>/databases/` (OpenSpec change make-core-database-multiplatform, design D6):
 * the counterpart of Android's `Context.getDatabasePath`. Application Support, not Documents: app
 * data the user shouldn't see in the Files app. Same entities, DAOs, migrations and configuration
 * as Android ([configure]), on the system SQLite through [NativeSQLiteDriver]. Build it once and
 * keep the instance (Koin, later in Phase 2).
 */
@OptIn(ExperimentalForeignApi::class)
fun createExpenseManagerDatabase(
    legacyCurrencyCodeProvider: LegacyCurrencyCodeProvider,
    directory: String = defaultDatabaseDirectory(),
): ExpenseManagerDatabase {
    NSFileManager.defaultManager.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
    return Room.databaseBuilder<ExpenseManagerDatabase>(name = "$directory/$DATABASE_NAME")
        .configure(NativeSQLiteDriver(), legacyCurrencyCodeProvider)
}

@OptIn(ExperimentalForeignApi::class)
private fun defaultDatabaseDirectory(): String {
    val supportDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(supportDirectory?.path) { "No Application Support directory" } + "/databases"
}
