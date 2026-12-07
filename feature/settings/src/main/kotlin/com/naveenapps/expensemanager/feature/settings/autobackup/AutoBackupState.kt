package com.naveenapps.expensemanager.feature.settings.autobackup

import com.naveenapps.expensemanager.core.model.AutoBackupSettings
import com.naveenapps.expensemanager.core.model.BackupFile
import com.naveenapps.expensemanager.core.repository.CloudAutoBackupState
import com.naveenapps.expensemanager.core.repository.CloudBackup

/** State of the Backup page: status, folder, schedule and recent backups. */
data class AutoBackupState(
    /** Null until loaded from storage. */
    val settings: AutoBackupSettings? = null,
    val backups: List<BackupFile> = emptyList(),
    val isBackingUp: Boolean = false,
    /** Non-null while the "share with a passphrase?" dialog is showing for this backup. */
    val shareCandidate: BackupFile? = null,
    val isPreparingShare: Boolean = false,
    val drive: DriveState = DriveState(),
)

/** The optional Google Drive part of the page. Nothing here is saved: Drive is asked again each visit. */
data class DriveState(
    /** Google has been asked and the Drive backups below were loaded in this visit. */
    val isConnected: Boolean = false,
    /** A Drive call (or Google's dialog) is in progress. */
    val isBusy: Boolean = false,
    val backups: List<CloudBackup> = emptyList(),
    val dialog: DriveDialog? = null,
    /** The scheduled upload setting (saved on this phone, so it is known even before connecting). */
    val auto: CloudAutoBackupState = CloudAutoBackupState(),
)

/** Which passphrase sheet is open. */
sealed interface DriveDialog {
    data object BackupPassphrase : DriveDialog

    /** The passphrase the scheduled uploads will use. */
    data object AutoPassphrase : DriveDialog

    data class RestorePassphrase(val backup: CloudBackup) : DriveDialog
}
