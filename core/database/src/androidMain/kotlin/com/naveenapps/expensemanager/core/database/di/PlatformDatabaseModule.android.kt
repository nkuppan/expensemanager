package com.naveenapps.expensemanager.core.database.di

import android.content.Context
import android.util.Log
import androidx.room3.Room
import androidx.room3.useWriterConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.naveenapps.expensemanager.core.database.DATABASE_NAME
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.LegacyCurrencyCodeProvider
import com.naveenapps.expensemanager.core.database.PendingDatabaseRestore
import com.naveenapps.expensemanager.core.database.configure
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

// Room on the SQLiteDriver APIs with the framework SQLite (AndroidSQLiteDriver): the same engine
// and file as before, without SupportSQLite (OpenSpec change move-database-to-sqlite-driver).
private fun buildDatabase(
    context: Context,
    legacyCurrencyCodeProvider: LegacyCurrencyCodeProvider,
): ExpenseManagerDatabase = Room.databaseBuilder(
    context,
    ExpenseManagerDatabase::class.java,
    DATABASE_NAME,
).configure(AndroidSQLiteDriver(), legacyCurrencyCodeProvider)

/**
 * Opens [database] now: Room opens the file, runs any migrations and validates the schema on the
 * first connection, so a backup it can't open fails here, as opening the SupportSQLite helper
 * did. Koin builds the database synchronously, so this blocks like that call did.
 */
private fun openNow(database: ExpenseManagerDatabase) = runBlocking { database.open() }

/** Makes Room open the file, which runs any pending migration. */
suspend fun ExpenseManagerDatabase.open() {
    useWriterConnection { transactor -> transactor.usePrepared("PRAGMA user_version") { it.step() } }
}

internal actual val platformDatabaseModule: Module = module {
    single {
        val context = androidContext()
        val legacyCurrencyCodeProvider = get<LegacyCurrencyCodeProvider>()
        // A restore is staged and then applied here, before Room opens the file.
        if (!PendingDatabaseRestore.applyIfPending(context, DATABASE_NAME)) {
            return@single buildDatabase(context, legacyCurrencyCodeProvider)
        }
        // Open the restored file now, so a backup Room can't migrate or validate is caught
        // here and the previous database put back, instead of crashing on every launch.
        val restored = buildDatabase(context, legacyCurrencyCodeProvider)
        try {
            openNow(restored)
            PendingDatabaseRestore.confirmRestored(context)
            restored
        } catch (e: Exception) {
            Log.e("DatabaseModule", "Restored database couldn't be opened, rolling back", e)
            restored.close()
            PendingDatabaseRestore.rollback(context, DATABASE_NAME)
            buildDatabase(context, legacyCurrencyCodeProvider)
        }
    }
}
