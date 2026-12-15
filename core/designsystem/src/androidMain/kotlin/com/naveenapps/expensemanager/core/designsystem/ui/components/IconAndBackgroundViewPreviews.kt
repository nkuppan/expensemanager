package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@Preview
@Composable
fun IconAndBackgroundViewPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        IconAndBackgroundView(
            icon = "account_balance_wallet",
            iconBackgroundColor = "#000000",
        )
        SmallIconAndBackgroundView(
            icon = "account_balance_wallet",
            iconBackgroundColor = "#000000",
            iconSize = 12.dp,
        )
    }
}
