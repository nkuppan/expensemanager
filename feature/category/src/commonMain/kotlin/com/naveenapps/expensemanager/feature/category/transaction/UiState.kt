package com.naveenapps.expensemanager.feature.category.transaction

import androidx.compose.runtime.Stable

/** The category spending tab's loading state (was core:common's UiState, Android-only). */
@Stable
sealed class UiState<out R> {

    data object Loading : UiState<Nothing>()

    data class Success<out T>(val data: T) : UiState<T>()

    data object Empty : UiState<Nothing>()
}
