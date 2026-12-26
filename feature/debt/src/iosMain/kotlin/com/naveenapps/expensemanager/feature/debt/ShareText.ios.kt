package com.naveenapps.expensemanager.feature.debt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.naveenapps.expensemanager.core.designsystem.ui.utils.presentShareSheet

@Composable
internal actual fun rememberShareText(): (title: String, text: String) -> Unit = remember {
    { _, text ->
        presentShareSheet(listOf(text))
    }
}
