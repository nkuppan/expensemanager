package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.ui.window.DialogProperties

/** What AttachmentViewer used before it moved to commonMain. */
internal actual fun fullScreenDialogProperties(): DialogProperties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
