package com.naveenapps.expensemanager.feature.transaction.list

import org.jetbrains.compose.resources.StringResource

sealed class TransactionListEvent {

    /** A transaction was deleted; offer to bring it back. */
    data object ShowUndoDelete : TransactionListEvent()

    data class ShowMessage(val message: StringResource) : TransactionListEvent()
}
