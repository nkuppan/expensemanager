package com.naveenapps.expensemanager.feature.debt

import androidx.compose.runtime.Composable

/** Shares plain text through the system share sheet: `share(title, text)`. */
@Composable
internal expect fun rememberShareText(): (title: String, text: String) -> Unit
