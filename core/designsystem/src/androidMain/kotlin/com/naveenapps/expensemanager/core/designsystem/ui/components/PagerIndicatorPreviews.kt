package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@EmPreviews
@Composable
private fun PagerIndicatorPreview() {
    ExpenseManagerPreviewTheme {
        PagerIndicator(pageCount = 3, currentPage = 1, description = "Budget 2 of 3")
    }
}
