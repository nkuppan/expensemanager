package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import kotlin.time.Clock

@Composable
@Preview
fun AppDatePickerDialogPreview() {
    ExpenseManagerPreviewTheme {
        AppDatePickerDialog(
            selectedDate = Clock.System.now(),
            onDateSelected = {},
        ) {}
    }
}
