package com.naveenapps.expensemanager.feature.transaction.di

import com.naveenapps.expensemanager.feature.transaction.recurring.RecurringTransactionsViewModel
import com.naveenapps.expensemanager.feature.transaction.recurring.edit.RecurringTransactionEditViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** The recurring list and edit screens (shared since OpenSpec change move-recurring-and-budget-details-to-common). */
val RecurringTransactionsViewModelModule = module {
    viewModel {
        RecurringTransactionsViewModel(
            getRecurringTransactionsUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            deleteRecurringTransactionUseCase = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
            categoryDisplayNames = get(),
        )
    }
    viewModel {
        RecurringTransactionEditViewModel(
            savedStateHandle = get(),
            findRecurringTransactionByIdUseCase = get(),
            updateRecurringTransactionUseCase = get(),
            deleteRecurringTransactionUseCase = get(),
            getCurrencyUseCase = get(),
            getAllAccountsUseCase = get(),
            getAllCategoryUseCase = get(),
            getFormattedAmountUseCase = get(),
            numberFormatRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
        )
    }
}
