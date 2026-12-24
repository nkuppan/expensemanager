package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@Preview
@Composable
private fun AttachmentPickerScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AttachmentPickerScreen(
            onTakePhoto = {},
            onChooseFromGallery = {},
        )
    }
}
