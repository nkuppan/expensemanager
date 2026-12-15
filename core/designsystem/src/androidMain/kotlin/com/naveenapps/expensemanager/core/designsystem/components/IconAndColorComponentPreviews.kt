package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@Composable
@EmPreviews
internal fun IconAndColorComponentPreview() {
    ExpenseManagerPreviewTheme(padding = 16.dp) {
        IconAndColorComponent(
            selectedColor = "#000000",
            selectedIcon = "account_balance",
            onColorSelection = {},
            onIconSelection = {},
        )
    }
}
