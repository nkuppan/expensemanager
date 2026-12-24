package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@EmPreviews
@Composable
private fun AmountViewPreview() {
    val amount = "100000.0$"
    ExpenseManagerPreviewTheme {
        Column(
            modifier = Modifier.padding(EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            AmountInfoWidget(
                expenseAmount = amount,
                incomeAmount = amount,
                balanceAmount = amount,
                transactionPeriod = "This Month(Oct 2023)",
            )
            AmountInfoWidgetCompact(
                expenseAmount = amount,
                incomeAmount = amount,
                balanceAmount = amount,
                transactionPeriod = "This Month(Oct 2023)",
            )
        }
    }
}
