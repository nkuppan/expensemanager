package com.naveenapps.expensemanager.core.database.di

import com.naveenapps.expensemanager.core.database.createExpenseManagerDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * Koin property with the folder for the database; tests set it to a temporary folder.
 * Default: Application Support/databases.
 */
const val DATABASE_DIRECTORY_PROPERTY = "databaseDirectory"

internal actual val platformDatabaseModule: Module = module {
    single {
        val directory: String? = getPropertyOrNull(DATABASE_DIRECTORY_PROPERTY)
        if (directory != null) createExpenseManagerDatabase(get(), directory) else createExpenseManagerDatabase(get())
    } onClose { database -> database?.close() }
}
