package com.naveenapps.expensemanager.feature.transaction.di

import com.naveenapps.expensemanager.feature.transaction.create.receipt.ReceiptTextReader
import org.koin.dsl.module

/**
 * What the shared form needs from iOS (OpenSpec change make-transaction-form-multiplatform, design
 * D7): no receipt text recognition yet, so a reader that finds nothing.
 */
val TransactionFormIosModule = module {
    factory<ReceiptTextReader> { ReceiptTextReader { null } }
}
