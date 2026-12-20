package com.naveenapps.expensemanager.feature.transaction.di

import com.naveenapps.expensemanager.feature.transaction.create.TransactionCreateViewModel
import com.naveenapps.expensemanager.feature.transaction.numberpad.NumberPadViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * The form's and the number pad's ViewModels, for Android and iOS (OpenSpec change
 * make-transaction-form-multiplatform, design D7). The platform provides `ReceiptTextReader`:
 * Android's ML Kit reader in TransactionViewModelModule, iOS's in its graph.
 */
val TransactionFormViewModelModule = module {
    viewModel {
        TransactionCreateViewModel(
            savedStateHandle = get(),
            getCurrencyUseCase = get(),
            getAllAccountsUseCase = get(),
            getAllCategoryUseCase = get(),
            getDefaultCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            findTransactionByIdUseCase = get(),
            addTransactionUseCase = get(),
            updateTransactionUseCase = get(),
            deleteTransactionUseCase = get(),
            settingsRepository = get(),
            imageStorageRepository = get(),
            appComposeNavigator = get(),
            numberFormatRepository = get(),
            feedbackRepository = get(),
            analyticsRepository = get(),
            budgetAlertTrigger = get(),
            createRecurringTransactionUseCase = get(),
            findRecurringTransactionByIdUseCase = get(),
            getFrequentTransactionsUseCase = get(),
            planRecurringTransactionUseCase = get(),
            sharedReceiptRepository = get(),
            receiptTextReader = get(),
            getPayeeSuggestionsUseCase = get(),
            suggestCategoryUseCase = get(),
            getAiConsentUseCase = get(),
            setAiConsentUseCase = get(),
            getAiTransactionDraftUseCase = get(),
            getAiEntryModeUseCase = get(),
            setAiEntryModeUseCase = get(),
        )
    }
    viewModel { NumberPadViewModel() }
}
