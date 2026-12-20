package com.naveenapps.expensemanager.feature.ai

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@EmPreviews
@Composable
private fun AiHubScreenPreview() {
    ExpenseManagerPreviewTheme {
        AiHubScreenContent(
            state = AiHubState(),
            onAction = {},
        )
    }
}
