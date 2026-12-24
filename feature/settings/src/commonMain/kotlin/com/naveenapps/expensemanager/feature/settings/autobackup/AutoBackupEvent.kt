package com.naveenapps.expensemanager.feature.settings.autobackup

import org.jetbrains.compose.resources.StringResource

sealed class AutoBackupEvent {

    /** Open the system folder picker. */
    data object PickFolder : AutoBackupEvent()

    /** Open the share sheet for the content:// [uri]. */
    data class ShareFile(val uri: String) : AutoBackupEvent()

    /** Ask Google for an access token for the Drive folder (shows its dialog the first time). */
    data object RequestDriveToken : AutoBackupEvent()

    /** A Drive restore was staged: restart the app so it takes effect. */
    data object RestartApp : AutoBackupEvent()

    data class ShowMessage(val messageResId: StringResource) : AutoBackupEvent()
}
