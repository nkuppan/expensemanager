package com.naveenapps.expensemanager.feature.transaction.di

import com.naveenapps.expensemanager.feature.transaction.create.receipt.ReceiptTextReader
import com.naveenapps.expensemanager.feature.transaction.create.receipt.VisionReceiptTextReader
import com.naveenapps.expensemanager.feature.transaction.search.CategoryDisplayNames
import com.naveenapps.expensemanager.feature.transaction.search.IosCategoryDisplayNames
import org.koin.dsl.module

/**
 * What the shared form needs from iOS (OpenSpec change make-transaction-form-multiplatform, design
 * D7): receipt text recognition with Vision.
 */
val TransactionFormIosModule = module {
    // Apple's Vision, on the device (OpenSpec change add-ios-receipt-scan).
    factory<ReceiptTextReader> { VisionReceiptTextReader() }
    // Search matches the category names as shown, in the app's language.
    factory<CategoryDisplayNames> { IosCategoryDisplayNames() }
}
