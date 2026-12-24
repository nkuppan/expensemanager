package com.naveenapps.expensemanager.feature.category.selection

import androidx.compose.runtime.Composable

/** A brief message over the screen: Android's Toast; iOS has none yet. */
@Composable
internal expect fun rememberShortMessage(): (String) -> Unit
