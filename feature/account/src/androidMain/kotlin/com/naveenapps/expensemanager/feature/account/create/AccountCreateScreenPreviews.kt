package com.naveenapps.expensemanager.feature.account.create

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.TextFieldValue

@EmPreviews
@Composable
private fun AccountCreateStatePreview() {
    val nameField = TextFieldValue(
        value = "",
        valueError = false,
        onValueChange = { },
    )
    val selectedColorField = TextFieldValue(
        value = "#000000",
        valueError = false,
        onValueChange = { },
    )
    val selectedIconField = TextFieldValue(
        value = "account_balance_wallet",
        valueError = false,
        onValueChange = { },
    )
    val accountField = TextFieldValue(
        value = AccountType.CREDIT,
        valueError = false,
        onValueChange = { },
    )
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AccountCreateScaffoldView(
            state = AccountCreateState(
                name = nameField,
                type = accountField,
                color = selectedColorField,
                icon = selectedIconField,
                creditLimit = nameField,
                currency = Currency("$", ""),
                totalAmount = "$ 0.0",
                totalAmountTone = AmountTone.POSITIVE,
                amount = nameField,
                showDeleteButton = false,
                showDeleteDialog = false,
            ),
            onAction = {},
        )
    }
}
