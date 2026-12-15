package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.Amount

@EmPreviews
@Composable
fun TransactionUiStatePreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        EmCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EmTheme.spacing.lg),
        ) {
            TransactionItem(
                categoryName = "Utilities",
                categoryIcon = "agriculture",
                categoryColor = "#A65A56",
                fromAccountName = "Card-xxx",
                fromAccountIcon = "account_balance",
                fromAccountColor = "#A65A56",
                amount = Amount(amount = 300.0, amountString = "300 ₹"),
                date = "15/11/2019",
                notes = "Sample notes given as per transaction",
            )
        }
    }
}
