package com.naveenapps.expensemanager.feature.account.selection

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.selection.AccountSelectionScreen
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.account.list.getRandomAccountUiModel

@Preview
@Composable
private fun AccountSelectionScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        val accounts = getRandomAccountUiModel(10)
        AccountSelectionScreen(
            accounts = accounts,
            selectedAccount = accounts.firstOrNull(),
            onItemSelection = {},
            createNewCallback = {},
        )
    }
}
