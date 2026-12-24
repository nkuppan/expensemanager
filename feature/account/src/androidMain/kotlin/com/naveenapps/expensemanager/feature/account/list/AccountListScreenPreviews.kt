package com.naveenapps.expensemanager.feature.account.list

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.selection.AccountItem
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.AmountTone

@Preview
@Composable
private fun DashBoardAccountItemPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        DashBoardAccountItem(
            modifier = Modifier
                .wrapContentWidth()
                .padding(EmTheme.spacing.lg),
            name = "Utilities is having a lengthy one",
            icon = "credit_card",
            amount = "100.00$",
            availableCreditLimit = "Available Limit 100.00$",
            amountTextColor = EmTheme.colors.income,
        )
    }
}

@Preview
@Composable
private fun AccountItemPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AccountItem(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = EmTheme.spacing.lg,
                    end = EmTheme.spacing.lg,
                    top = EmTheme.spacing.md,
                    bottom = EmTheme.spacing.md,
                ),
            name = "Utilities",
            icon = "credit_card",
            iconBackgroundColor = "#000000",
            amount = "$100.00",
            subtitle = "Available limit ₹ 5,14,000.00",
            amountTone = AmountTone.POSITIVE,
        )
    }
}

@Preview
@Composable
private fun AccountListItemEmptyStatePreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AccountListContentView(
            state = AccountListState(
                accounts = emptyList(),
                showReOrder = true,
            ),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun AccountListItemSuccessStatePreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AccountListContentView(
            state = AccountListState(
                accounts = getRandomAccountUiModel(10),
                showReOrder = true,
                assetsAmount = Amount(amount = 1500.0, amountString = "1500.0$"),
                liabilitiesAmount = Amount(amount = 500.0, amountString = "500.0$"),
                totalAmount = Amount(amount = 1000.0, amountString = "1000.0$"),
                totalAmountTextColor = AmountTone.POSITIVE,
            ),
            onAction = {},
        )
    }
}
