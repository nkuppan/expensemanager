package com.naveenapps.expensemanager.feature.account.reorder

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.account.list.getRandomAccountData

@EmPreviews
@Composable
fun AccountReOrderScaffoldViewPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AccountReOrderScaffoldView(
            state = AccountReOrderState(
                accounts = getRandomAccountData(5),
                showSaveButton = true,
            ),
            onAction = {},
        )
    }
}
