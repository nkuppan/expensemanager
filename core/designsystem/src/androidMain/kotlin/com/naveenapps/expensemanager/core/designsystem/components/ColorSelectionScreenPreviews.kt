package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@EmPreviews
@Composable
private fun ColorSelectionPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        ColorSelectionScreen(
            selectedColorValue = colors[2].toColorInt(), // Example: Selects "#D32F2F"
            onColorPicked = {},
        )
    }
}
