package com.naveenapps.expensemanager.feature.transaction.list

sealed class TransactionListAction {

    data object ClosePage : TransactionListAction()

    data object OpenCreateTransaction : TransactionListAction()

    data class OpenEdiTransaction(val transactionId: String) : TransactionListAction()

    data class Search(val query: String) : TransactionListAction()

    /** Search all time, or only the selected period. */
    data class SetSearchScope(val scope: SearchScope) : TransactionListAction()

    data object OpenRecurringTransactions : TransactionListAction()

    data class DeleteTransaction(val transactionId: String) : TransactionListAction()

    /** The user tapped "Undo" on the snackbar shown after a delete. */
    data object UndoDelete : TransactionListAction()

    /** The undo snackbar went away without "Undo": the delete is final. */
    data object UndoExpired : TransactionListAction()

    /** Opens the amount range sheet, filled with the saved range. */
    data object ShowAmountFilter : TransactionListAction()

    data object DismissAmountFilter : TransactionListAction()

    data class ChangeAmountFilterMin(val value: String) : TransactionListAction()

    data class ChangeAmountFilterMax(val value: String) : TransactionListAction()

    /** Saves the typed range and closes the sheet. */
    data object ApplyAmountFilter : TransactionListAction()

    /** Removes the saved range (the chip's close icon, or Clear in the sheet). */
    data object ClearAmountFilter : TransactionListAction()
}
