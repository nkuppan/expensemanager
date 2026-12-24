package com.naveenapps.expensemanager.feature.account.selection

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.account.list.getRandomAccountUiModel

@Preview
@Composable
private fun MultipleAccountSelectionScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        val accounts = getRandomAccountUiModel(10)
        MultipleAccountSelectionScreen(
            accounts = accounts,
            selectedAccounts = listOf(accounts[0], accounts[1]),
            onApplyChanges = {},
            onSetSelection = { _, _ -> },
            onItemSelection = null,
        )
    }
}
