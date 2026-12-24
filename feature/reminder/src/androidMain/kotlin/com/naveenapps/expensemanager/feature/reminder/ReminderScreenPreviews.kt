package com.naveenapps.expensemanager.feature.reminder

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@EmPreviews
@Composable
fun ReminderScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        ReminderScreenContent(
            state = ReminderState(
                reminderStatus = true,
            ),
            onAction = {},
        )
    }
}
