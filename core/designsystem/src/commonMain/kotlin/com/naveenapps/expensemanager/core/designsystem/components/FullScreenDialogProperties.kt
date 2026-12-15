package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.ui.window.DialogProperties

/**
 * Dialog properties for a full-screen dialog that draws behind the system bars (the attachment
 * viewer). Android turns off `decorFitsSystemWindows`, a parameter only its `DialogProperties`
 * has; iOS uses the shared ones (OpenSpec change move-remaining-designsystem-components-to-common,
 * "Found while applying", group 3).
 */
internal expect fun fullScreenDialogProperties(): DialogProperties
