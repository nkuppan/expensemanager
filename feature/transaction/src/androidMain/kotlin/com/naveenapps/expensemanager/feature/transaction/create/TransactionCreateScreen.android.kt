package com.naveenapps.expensemanager.feature.transaction.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.naveenapps.expensemanager.core.repository.ShareRepository
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/**
 * Android's entry point, unchanged for `:app`: the shared form, with Play's in-app review through
 * the Activity-scoped [ShareRepository] (OpenSpec change make-transaction-form-multiplatform, D5).
 */
@Composable
fun TransactionCreateScreen(
    shareRepository: ShareRepository,
    viewModel: TransactionCreateViewModel = koinViewModel(),
) {
    val coroutineScope = rememberCoroutineScope()
    TransactionCreateRoute(
        onRequestReview = {
            coroutineScope.launch {
                shareRepository.requestInAppReview()
            }
        },
        viewModel = viewModel,
    )
}
