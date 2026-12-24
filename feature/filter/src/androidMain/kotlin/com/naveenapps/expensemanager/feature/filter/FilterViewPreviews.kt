package com.naveenapps.expensemanager.feature.filter

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.TransactionType

@Preview
@Composable
fun FilterViewPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        Column {
            FilterContentView(
                filterState = FilterState(
                    date = "This Month (11/2023)",
                    showBackward = false,
                    showForward = false,
                    selectedTransactionTypes = emptyList(),
                    selectedAccounts = emptyList(),
                    selectedCategories = emptyList(),
                    showDateFilter = false,
                    showTypeFilter = false,
                    dateRangeType = DateRangeType.ALL,
                ),
                onAction = {},
                modifier = Modifier.fillMaxWidth(),
            )
            FilterContentView(
                filterState = FilterState(
                    date = "This Month (11/2023)",
                    showBackward = true,
                    showForward = true,
                    selectedTransactionTypes = listOf(
                        TransactionType.TRANSFER,
                        TransactionType.INCOME,
                    ),
                    selectedAccounts = emptyList(),
                    selectedCategories = emptyList(),
                    showDateFilter = false,
                    showTypeFilter = false,
                    dateRangeType = DateRangeType.ALL,
                ),
                onAction = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
