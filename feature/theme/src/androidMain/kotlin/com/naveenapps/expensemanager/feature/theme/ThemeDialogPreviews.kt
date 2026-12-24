package com.naveenapps.expensemanager.feature.theme

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmSelectionSheet
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode

@Preview
@Composable
fun ThemeDialogViewPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        ThemeDialogViewContent(
            onConfirm = {},
            selectedTheme = Theme(ThemeMode.LIGHT),
            themes = listOf(
                Theme(ThemeMode.LIGHT),
                Theme(ThemeMode.DARK),
                Theme(ThemeMode.BATTERY_SAVER),
                Theme(ThemeMode.SYSTEM),
            ),
        )
    }
}
