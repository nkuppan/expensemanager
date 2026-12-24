package com.naveenapps.expensemanager.feature.debt

import androidx.compose.runtime.Composable

/**
 * Opens the system contact picker. Android reports the picked contact as its Uri ([onPicked]; the
 * view model reads the name through ContactRepository); iOS's picker gives the name itself
 * ([onNamePicked], no Contacts permission). [onUnavailable] when no app can pick one. Null where
 * there is no picker, so the screen hides the button.
 */
@Composable
internal expect fun rememberContactPicker(
    onPicked: (String) -> Unit,
    onNamePicked: (String) -> Unit,
    onUnavailable: () -> Unit,
): (() -> Unit)?
