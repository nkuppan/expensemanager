package com.naveenapps.expensemanager.feature.settings.restore

import org.jetbrains.compose.resources.StringResource

sealed class RestoreEvent {

    /** Open the system "open document" picker. */
    data object PickFile : RestoreEvent()

    data class ShowMessage(val messageResId: StringResource) : RestoreEvent()

    /** A restore was staged; restarting swaps it in before the database is opened. */
    data object RestartApp : RestoreEvent()
}
