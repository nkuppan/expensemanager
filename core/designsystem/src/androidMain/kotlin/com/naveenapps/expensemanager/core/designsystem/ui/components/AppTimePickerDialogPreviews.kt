package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@Composable
@Preview
fun AppTimePickerDialogPreview() {
    ExpenseManagerPreviewTheme {
        AppTimePickerDialog(
            reminderTimeState = Triple(10, 0, false),
            onTimeSelected = {},
        ) {}
    }
}
