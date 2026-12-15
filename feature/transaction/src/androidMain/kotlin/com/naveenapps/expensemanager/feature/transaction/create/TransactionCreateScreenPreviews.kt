package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.core.model.TransactionType

@EmPreviews
@Composable
private fun TransactionCreateStateForTransferPreview() {
    val amountField = TextFieldValue(value = "", valueError = false, onValueChange = {})
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionCreateScreenContent(
            state = getTransactionState(amountField, TransactionType.TRANSFER),
            onAction = {},
        )
    }
}

@EmPreviews
@Composable
private fun TransactionCreateStateForIncomePreview() {
    val amountField = TextFieldValue(value = "", valueError = false, onValueChange = {})
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionCreateScreenContent(
            state = getTransactionState(amountField, TransactionType.INCOME),
            onAction = {},
        )
    }
}
