package com.naveenapps.expensemanager.core.designsystem.utils

import androidx.compose.runtime.Composable

/**
 * Calls [onBack] instead of going back while [enabled]. Android uses the activity's
 * OnBackPressedDispatcher (as before this was shared); iOS uses Navigation Event's
 * NavigationBackHandler, which receives the edge-swipe back gesture (OpenSpec change
 * move-remaining-designsystem-components-to-common, design D5).
 */
@Composable
expect fun BackHandler(enabled: Boolean = true, onBack: () -> Unit)
