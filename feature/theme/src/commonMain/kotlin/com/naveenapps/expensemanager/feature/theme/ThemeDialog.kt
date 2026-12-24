package com.naveenapps.expensemanager.feature.theme

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmSelectionSheet
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.feature.theme.resources.Res
import com.naveenapps.expensemanager.feature.theme.resources.choose_theme
import org.jetbrains.compose.resources.stringResource

@Composable
fun ThemeDialogView(
    complete: () -> Unit,
) {
    val viewModel: ThemeViewModel = org.koin.compose.viewmodel.koinViewModel()

    val selectedTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val themes by viewModel.themes.collectAsStateWithLifecycle()

    ThemeDialogViewContent(
        selectedTheme = selectedTheme,
        themes = themes,
        onConfirm = {
            viewModel.setTheme(it)
            complete.invoke()
        },
    )
}

@Composable
fun ThemeDialogViewContent(
    onConfirm: (Theme?) -> Unit,
    selectedTheme: Theme,
    themes: List<Theme> = emptyList(),
) {
    // Choosing closes the sheet; closing it without choosing reports null.
    var chosen by remember { mutableStateOf(false) }
    EmSelectionSheet(
        title = stringResource(Res.string.choose_theme),
        options = themes.map { it.displayTitle() },
        selectedIndex = themes.indexOfFirst { it.mode == selectedTheme.mode },
        onSelect = {
            chosen = true
            onConfirm(themes[it])
        },
        onDismissRequest = { if (!chosen) onConfirm(null) },
    )
}
