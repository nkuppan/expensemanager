package com.naveenapps.expensemanager.core.designsystem.em

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@EmPreviews
@Composable
private fun EmPageIndicatorPreview() {
    ExpenseManagerPreviewTheme {
        EmPageIndicator(count = 6, current = 1, contentDescription = "Step 2 of 6")
    }
}
