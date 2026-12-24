package com.naveenapps.expensemanager.feature.filter.type

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.TransactionType

@EmPreviews
@Composable
fun FilterTypeSelectionPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        FilterSelectionView(
            modifier = Modifier.fillMaxSize(),
            state = FilterTypeState(
                categories = listOf(getCategory(1), getCategory(2)),
                selectedCategories = listOf(getCategory(1)),
                accounts = listOf(getAccount(1), getAccount(2)),
                selectedAccounts = listOf(getAccount(1)),
                transactionTypes = TransactionType.entries,
                selectedTransactionTypes = listOf(TransactionType.INCOME),
            ),
            onAction = {},
        )
    }
}
