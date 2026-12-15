package com.naveenapps.expensemanager.feature.transaction.create.receipt

import androidx.compose.runtime.Composable

// Google's document scanner from Play services (ReceiptScanner.kt), as before.
@Composable
internal actual fun rememberPlatformReceiptScanner(
    onScanned: (String) -> Unit,
    onPreparing: () -> Unit,
    onFailed: () -> Unit,
): (() -> Unit)? = rememberReceiptScanner(onScanned = onScanned, onPreparing = onPreparing, onFailed = onFailed)
