package com.naveenapps.expensemanager.core.database.di

import com.naveenapps.expensemanager.core.database.DatabaseEraser
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/** This platform's [ExpenseManagerDatabase], built once (Android also applies a staged restore). */
internal expect val platformDatabaseModule: Module

val DatabaseModule = module {
    includes(platformDatabaseModule)
    single { get<ExpenseManagerDatabase>().categoryDao() }
    single { get<ExpenseManagerDatabase>().accountDao() }
    single { get<ExpenseManagerDatabase>().transactionDao() }
    single { get<ExpenseManagerDatabase>().budgetDao() }
    single { get<ExpenseManagerDatabase>().recurringTransactionDao() }
    single { get<ExpenseManagerDatabase>().debtDao() }
    single { get<ExpenseManagerDatabase>().tagDao() }
    single<DatabaseEraser> { DatabaseEraser { get<ExpenseManagerDatabase>().clearAllTables() } }
}
