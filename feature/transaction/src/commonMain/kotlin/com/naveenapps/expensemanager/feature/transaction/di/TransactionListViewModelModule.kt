package com.naveenapps.expensemanager.feature.transaction.di

import com.naveenapps.expensemanager.feature.transaction.list.TransactionListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * The transaction list (shared since OpenSpec change move-transaction-list-to-common). Each platform
 * binds `CategoryDisplayNames`: Android in the app's language, iOS the stored names for now.
 */
val TransactionListViewModelModule = module {
    viewModel {
        TransactionListViewModel(
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            getTransactionWithFilterUseCase = get(),
            appCoroutineDispatchers = get(),
            appComposeNavigator = get(),
            deleteTransactionUseCase = get(),
            addTransactionUseCase = get(),
            imageStorageRepository = get(),
            analyticsRepository = get(),
            getDebtActivityUseCase = get(),
            getTransactionListAmountRangeUseCase = get(),
            updateTransactionListAmountRangeUseCase = get(),
            numberFormatRepository = get(),
            categoryDisplayNames = get(),
        )
    }
}
