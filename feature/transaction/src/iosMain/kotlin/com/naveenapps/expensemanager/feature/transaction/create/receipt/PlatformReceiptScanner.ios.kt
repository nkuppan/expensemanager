package com.naveenapps.expensemanager.feature.transaction.create.receipt

import androidx.compose.runtime.Composable

// No receipt scanning on iOS in v1 (decided 14 Dec): the form hides the chip.
@Composable
internal actual fun rememberPlatformReceiptScanner(
    onScanned: (String) -> Unit,
    onPreparing: () -> Unit,
    onFailed: () -> Unit,
): (() -> Unit)? = null
