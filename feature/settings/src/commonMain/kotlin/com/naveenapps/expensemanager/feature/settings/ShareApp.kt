package com.naveenapps.expensemanager.feature.settings

import androidx.compose.runtime.Composable

/** Word-of-mouth: shares a short pitch plus the store link through the system share sheet. */
@Composable
internal expect fun rememberShareApp(): () -> Unit

/** Opens the system's per-app language setting, or null where the app picks the language itself (Android). */
@Composable
internal expect fun rememberOpenSystemLanguageSettings(): (() -> Unit)?
