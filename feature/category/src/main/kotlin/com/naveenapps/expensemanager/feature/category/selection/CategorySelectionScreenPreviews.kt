package com.naveenapps.expensemanager.feature.category.selection

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.selection.CategorySelectionScreen
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.category.list.getRandomCategoryData

@Preview
@Composable
private fun CategorySelectionScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        CategorySelectionScreen(
            categories = getRandomCategoryData(),
            selectedCategory = getRandomCategoryData().firstOrNull(),
            createNewCallback = {},
        )
    }
}
