package com.naveenapps.expensemanager.core.database

import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * The one Room configuration every platform builds the database with (OpenSpec change
 * make-core-database-multiplatform, design D4): the platform's own SQLite driver, queries on the
 * I/O dispatcher, and every hand-written migration. Only the builder (where the file lives) and
 * the driver differ per platform, so the configuration can't drift between them.
 */
fun RoomDatabase.Builder<ExpenseManagerDatabase>.configure(
    driver: SQLiteDriver,
    legacyCurrencyCodeProvider: LegacyCurrencyCodeProvider,
): ExpenseManagerDatabase = setDriver(driver)
    .setQueryCoroutineContext(Dispatchers.IO)
    .addMigrations(*allMigrations(legacyCurrencyCodeProvider))
    .build()
