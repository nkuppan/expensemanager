package com.naveenapps.expensemanager.feature.settings

import androidx.compose.runtime.Composable

/** Word-of-mouth: shares a short pitch plus the store link through the system share sheet. */
@Composable
internal expect fun rememberShareApp(): () -> Unit

/** Opens the system's per-app language setting, or null where the app picks the language itself (Android). */
@Composable
internal expect fun rememberOpenSystemLanguageSettings(): (() -> Unit)?

/**
 * Whether the platform can block screenshots (Android's FLAG_SECURE). iOS can't, so there the
 * setting hides the app's content in the app switcher instead (OpenSpec change add-ios-app-lock, D3).
 */
internal expect val canBlockScreenshots: Boolean
