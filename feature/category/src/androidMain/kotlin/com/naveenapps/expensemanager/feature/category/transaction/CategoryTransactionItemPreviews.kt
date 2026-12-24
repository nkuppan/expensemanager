package com.naveenapps.expensemanager.feature.category.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.common.utils.toPercentString
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountSize
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountText
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.em.EmProgress
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.IconAndBackgroundView
import com.naveenapps.expensemanager.core.designsystem.ui.components.SmallIconAndBackgroundView
import com.naveenapps.expensemanager.core.designsystem.ui.extensions.toColor

@EmPreviews
@Composable
private fun CategoryTransactionSmallItemPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        CategoryTransactionSmallItem(
            modifier = Modifier
                .fillMaxWidth(),
            name = "Utilities",
            icon = "account_balance",
            iconBackgroundColor = "#000000",
            amount = "$100.00",
        )
    }
}

@EmPreviews
@Composable
private fun CategoryTransactionItemPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        CategoryTransactionItem(
            modifier = Modifier
                .fillMaxWidth(),
            name = "Utilities",
            icon = "account_balance",
            iconBackgroundColor = "#000000",
            amount = "$100.00",
            percentage = 0.5f,
        )
    }
}
