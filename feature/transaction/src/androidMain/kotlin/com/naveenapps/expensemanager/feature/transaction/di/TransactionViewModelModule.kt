package com.naveenapps.expensemanager.feature.transaction.di

import com.naveenapps.expensemanager.feature.transaction.create.receipt.MlKitReceiptTextReader
import com.naveenapps.expensemanager.feature.transaction.create.receipt.ReceiptTextReader
import com.naveenapps.expensemanager.feature.transaction.search.CategoryDisplayNames
import com.naveenapps.expensemanager.feature.transaction.search.LocalizedCategoryDisplayNames
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val TransactionViewModelModule = module {
    // The form and the number pad (shared with iOS, OpenSpec change make-transaction-form-multiplatform, D7).
    includes(TransactionFormViewModelModule, TransactionListViewModelModule, RecurringTransactionsViewModelModule)

    // Category names as shown in the app's language, so search matches translated names.
    factory<CategoryDisplayNames> { LocalizedCategoryDisplayNames(androidContext(), get()) }
    factory<ReceiptTextReader> { MlKitReceiptTextReader(androidContext()) }
}
