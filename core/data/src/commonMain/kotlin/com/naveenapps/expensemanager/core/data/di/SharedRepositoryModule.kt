package com.naveenapps.expensemanager.core.data.di

import com.naveenapps.expensemanager.core.data.repository.AccountRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.AiConsentRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.AiEntryModeRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.AiGuideRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.BudgetRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CategoryRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.CurrencyRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.DateRangeFilterRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.DebtRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.OnboardingRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.RecurringTransactionRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.ReminderTimeRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.SettingsRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.TransactionListFilterRepositoryImpl
import com.naveenapps.expensemanager.core.data.repository.TransactionRepositoryImpl
import com.naveenapps.expensemanager.core.repository.AccountRepository
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiEntryModeRepository
import com.naveenapps.expensemanager.core.repository.AiGuideRepository
import com.naveenapps.expensemanager.core.repository.BudgetRepository
import com.naveenapps.expensemanager.core.repository.CategoryRepository
import com.naveenapps.expensemanager.core.repository.CurrencyRepository
import com.naveenapps.expensemanager.core.repository.DateRangeFilterRepository
import com.naveenapps.expensemanager.core.repository.DebtRepository
import com.naveenapps.expensemanager.core.repository.OnboardingRepository
import com.naveenapps.expensemanager.core.repository.RecurringTransactionRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.repository.TransactionListFilterRepository
import com.naveenapps.expensemanager.core.repository.TransactionRepository
import org.koin.dsl.module

/**
 * The repositories whose code is shared (OpenSpec change wire-koin-for-ios): Android's
 * RepositoryModule includes this module, and so does the iOS graph in :shared.
 */
val SharedRepositoryModule = module {
    single<AiConsentRepository> { AiConsentRepositoryImpl(dataStore = get()) }
    single<AiEntryModeRepository> { AiEntryModeRepositoryImpl(dataStore = get()) }
    single<AiGuideRepository> { AiGuideRepositoryImpl(dataStore = get()) }
    single<DateRangeFilterRepository> {
        DateRangeFilterRepositoryImpl(
            dataStore = get(),
            dispatcher = get(),
        )
    }
    single<DebtRepository> { DebtRepositoryImpl(dao = get(), dispatchers = get()) }
    single<RecurringTransactionRepository> {
        RecurringTransactionRepositoryImpl(
            dao = get(),
            dispatchers = get(),
        )
    }
    single<CurrencyRepository> {
        CurrencyRepositoryImpl(
            dispatchers = get(),
            dataStore = get(),
            numberFormatRepository = get(),
        )
    }
    single<AccountRepository> {
        AccountRepositoryImpl(
            accountDao = get(),
            dispatchers = get(),
        )
    }
    single<BudgetRepository> {
        BudgetRepositoryImpl(
            budgetDao = get(),
            dispatchers = get(),
        )
    }
    single<ReminderTimeRepository> {
        ReminderTimeRepositoryImpl(
            dataStore = get(),
            deviceLocalDataStore = get(),
            dispatchers = get(),
        )
    }
    single<OnboardingRepository> { OnboardingRepositoryImpl(dataStore = get(), dispatchers = get()) }
    single<SettingsRepository> {
        SettingsRepositoryImpl(
            dataStore = get(),
            dispatchers = get(),
        )
    }
    single<TransactionListFilterRepository> {
        TransactionListFilterRepositoryImpl(
            dataStore = get(),
            dispatchers = get(),
        )
    }
    single<TransactionRepository> {
        TransactionRepositoryImpl(
            transactionDao = get(),
            accountDao = get(),
            categoryDao = get(),
            dispatchers = get(),
        )
    }
    single<CategoryRepository> {
        CategoryRepositoryImpl(
            categoryDao = get(),
            dispatchers = get(),
        )
    }
}
