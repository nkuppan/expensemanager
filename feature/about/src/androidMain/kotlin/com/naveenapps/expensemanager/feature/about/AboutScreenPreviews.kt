package com.naveenapps.expensemanager.feature.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@Composable
@EmPreviews
fun AboutUsScreenScaffoldViewPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AboutUsScreenScaffoldView(appVersion = "1.0.0") { }
    }
}
