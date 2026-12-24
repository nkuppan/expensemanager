package com.naveenapps.expensemanager.feature.transaction.recurring.edit

import org.jetbrains.compose.resources.StringResource

sealed class RecurringTransactionEditEvent {
    data class ShowMessage(val message: StringResource) : RecurringTransactionEditEvent()
}
