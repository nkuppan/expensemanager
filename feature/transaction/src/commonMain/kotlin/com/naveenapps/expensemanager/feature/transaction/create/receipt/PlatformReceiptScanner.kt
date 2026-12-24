package com.naveenapps.expensemanager.feature.transaction.create.receipt

import androidx.compose.runtime.Composable

/**
 * Opens the platform's receipt scanner, or null where there is none (iOS for now), in which case
 * the form hides "Scan receipt" (OpenSpec change make-transaction-form-multiplatform, design D5).
 * [onScanned] gets the scanned image's Uri as a string.
 */
@Composable
internal expect fun rememberPlatformReceiptScanner(
    onScanned: (String) -> Unit,
    onPreparing: () -> Unit,
    onFailed: () -> Unit,
): (() -> Unit)?
