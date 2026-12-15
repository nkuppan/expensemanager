package com.naveenapps.expensemanager.feature.account.selection

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.selection.AccountItem
import com.naveenapps.expensemanager.core.designsystem.selection.AccountItemDefaults
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.account.R
import com.naveenapps.expensemanager.feature.account.list.getRandomAccountUiModel

@EmPreviews
@Composable
fun AccountItemPreview() {
    val account = getRandomAccountUiModel(0).first()

    ExpenseManagerPreviewTheme {
        AccountItem(
            name = account.name,
            icon = account.storedIcon.name,
            iconBackgroundColor = account.storedIcon.backgroundColor,
            amount = account.amount.amountString,
            amountTone = account.amountTone,
            onClick = { },
            trailingContent = { AccountItemDefaults.ChevronTrailing() },
        )

// Account with credit limit subtitle
        AccountItem(
            name = account.name,
            icon = account.storedIcon.name,
            iconBackgroundColor = account.storedIcon.backgroundColor,
            subtitle = if (account.availableCreditLimit?.amountString?.isNotBlank() == true) {
                stringResource(R.string.available_limit)
            } else {
                null
            },
            amount = account.amount.amountString,
            amountTone = account.amountTone,
            onClick = { },
        )

// Selection screen — no amount, just checkmark
        AccountItem(
            name = account.name,
            icon = account.storedIcon.name,
            iconBackgroundColor = account.storedIcon.backgroundColor,
            onClick = { },
            trailingContent = { AccountItemDefaults.SingleCheckedTrailing(true) },
        )
    }
}
