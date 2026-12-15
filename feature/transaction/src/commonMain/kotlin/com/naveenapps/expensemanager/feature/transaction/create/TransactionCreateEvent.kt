package com.naveenapps.expensemanager.feature.transaction.create

import org.jetbrains.compose.resources.StringResource

sealed class TransactionCreateEvent {

    // Fired at most once per install, only after enough transactions have been logged and
    // enough time has passed since install (see FeedbackRepository). The Composable observes
    // this and triggers Google Play's in-app review popup, since that needs an Activity.
    data object RequestReview : TransactionCreateEvent()

    // Shown in the screen's snackbar, e.g. when a save is rejected by validation.
    data class ShowMessage(val message: StringResource) : TransactionCreateEvent()
}
