package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.ui.window.DialogProperties

/** Full width on iOS; the viewer's content keeps clear of the notch with safeDrawingPadding. */
internal actual fun fullScreenDialogProperties(): DialogProperties = DialogProperties(usePlatformDefaultWidth = false)
