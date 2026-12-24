package com.naveenapps.expensemanager.feature.language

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
import com.naveenapps.expensemanager.core.model.AppLocale

@Preview
@Composable
fun LanguageDialogViewPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        LanguageDialogViewContent(
            onConfirm = {},
            selectedLocale = AppLocale(""),
            locales = listOf(
                AppLocale(""),
                AppLocale("en"),
                AppLocale("es"),
            ),
        )
    }
}
