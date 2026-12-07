package com.naveenapps.expensemanager.feature.settings.autobackup

import com.naveenapps.expensemanager.core.model.AutoBackupFrequency
import com.naveenapps.expensemanager.core.model.BackupFile
import com.naveenapps.expensemanager.core.repository.CloudBackup

sealed class AutoBackupAction {

    data object ClosePage : AutoBackupAction()

    data object BackupNow : AutoBackupAction()

    data object ChooseFolder : AutoBackupAction()

    /** Result of the system folder picker; null when the user backed out. */
    data class FolderSelected(val treeUri: String?) : AutoBackupAction()

    data object ToggleEnabled : AutoBackupAction()

    data class SelectFrequency(val frequency: AutoBackupFrequency) : AutoBackupAction()

    /** Opens the optional-passphrase dialog before sharing [backup]. */
    data class Share(val backup: BackupFile) : AutoBackupAction()

    /** An empty passphrase shares the backup as it is. */
    data class SubmitSharePassphrase(val passphrase: String) : AutoBackupAction()

    data object DismissShare : AutoBackupAction()

    /** Settings has one "Backup & restore" row; restoring starts from here. */
    data object OpenRestore : AutoBackupAction()

    /** Asks Google for access to the app's Drive folder, then lists its backups. */
    data object ConnectDrive : AutoBackupAction()

    data object DisconnectDrive : AutoBackupAction()

    /** Opens the (required) passphrase sheet for a new Drive backup. */
    data object BackupToDrive : AutoBackupAction()

    /** Opens the passphrase sheet for restoring [backup] from Drive. */
    data class RestoreFromDrive(val backup: CloudBackup) : AutoBackupAction()

    data class SubmitDrivePassphrase(val passphrase: String) : AutoBackupAction()

    data object DismissDriveDialog : AutoBackupAction()

    /** Turns scheduled Drive uploads on (asks for the passphrase) or off. */
    data object ToggleDriveAuto : AutoBackupAction()

    data class SetDriveWifiOnly(val wifiOnly: Boolean) : AutoBackupAction()

    /** Google's answer to [AutoBackupEvent.RequestDriveToken]; null if it was declined or failed. */
    data class DriveTokenReceived(val token: String?) : AutoBackupAction()
}
