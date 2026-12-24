package com.naveenapps.expensemanager.feature.settings.autobackup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.model.AutoBackupFrequency
import com.naveenapps.expensemanager.core.model.AutoBackupResult
import com.naveenapps.expensemanager.core.model.BackupFile
import com.naveenapps.expensemanager.core.model.BackupKind
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupScheduler
import com.naveenapps.expensemanager.core.repository.BackupException
import com.naveenapps.expensemanager.core.repository.CloudBackup
import com.naveenapps.expensemanager.core.repository.CloudBackupException
import com.naveenapps.expensemanager.core.repository.CloudBackupRepository
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_folder_error
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_folder_unavailable
import com.naveenapps.expensemanager.feature.settings.resources.backup_failed
import com.naveenapps.expensemanager.feature.settings.resources.backup_success
import com.naveenapps.expensemanager.feature.settings.resources.drive_backup_success
import com.naveenapps.expensemanager.feature.settings.resources.drive_failed
import com.naveenapps.expensemanager.feature.settings.resources.drive_network
import com.naveenapps.expensemanager.feature.settings.resources.drive_sign_in_failed
import com.naveenapps.expensemanager.feature.settings.resources.drive_storage_full
import com.naveenapps.expensemanager.feature.settings.resources.restore_invalid_file
import com.naveenapps.expensemanager.feature.settings.resources.restore_newer_version
import com.naveenapps.expensemanager.feature.settings.resources.restore_wrong_passphrase
import com.naveenapps.expensemanager.feature.settings.resources.share_backup_failed
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

/**
 * The Backup page: "Back up now", where backups go, the automatic schedule and the recent
 * backups, each of which can be shared (optionally protected with a passphrase).
 */
class AutoBackupViewModel(
    private val autoBackupRepository: AutoBackupRepository,
    private val autoBackupScheduler: AutoBackupScheduler,
    private val cloudBackupRepository: CloudBackupRepository,
    private val appComposeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AutoBackupState())
    val state = _state.asStateFlow()

    private val _event = Channel<AutoBackupEvent>()
    val event = _event.receiveAsFlow()

    /** What to do once Google has given an access token. */
    private sealed interface DriveOp {
        /** [silent]: reconnecting when the page opens, so no messages if it does not work. */
        data class Connect(val silent: Boolean) : DriveOp

        data class Backup(val passphrase: String) : DriveOp

        data class Restore(val backup: CloudBackup, val passphrase: String) : DriveOp
    }

    private var pendingDriveOp: DriveOp? = null

    init {
        val settings = autoBackupRepository.getSettings()
        settings
            .onEach { value -> _state.update { it.copy(settings = value) } }
            .launchIn(viewModelScope)
        // A new backup (here or from the schedule) or another folder changes the list.
        settings
            .map { it.folderUri to it.lastBackupAt }
            .distinctUntilChanged()
            .onEach { refreshBackups() }
            .launchIn(viewModelScope)
        updateDrive { it.copy(auto = cloudBackupRepository.autoBackupState()) }
        // Connected before: show the Drive backups again without asking.
        if (cloudBackupRepository.isRemembered()) startDriveOp(DriveOp.Connect(silent = true))
    }

    fun processAction(action: AutoBackupAction) {
        when (action) {
            AutoBackupAction.ClosePage -> appComposeNavigator.popBackStack()

            AutoBackupAction.BackupNow -> backupNow()

            AutoBackupAction.ChooseFolder -> sendEvent(AutoBackupEvent.PickFolder)

            is AutoBackupAction.FolderSelected -> folderSelected(action.treeUri)

            AutoBackupAction.ToggleEnabled -> toggleEnabled()

            is AutoBackupAction.SelectFrequency -> selectFrequency(action.frequency)

            is AutoBackupAction.Share -> _state.update { it.copy(shareCandidate = action.backup) }

            is AutoBackupAction.SubmitSharePassphrase -> share(action.passphrase)

            AutoBackupAction.DismissShare -> _state.update { it.copy(shareCandidate = null) }

            AutoBackupAction.OpenRestore -> appComposeNavigator.navigate(ExpenseManagerScreens.RestoreScreen)

            AutoBackupAction.ConnectDrive -> startDriveOp(DriveOp.Connect(silent = false))

            AutoBackupAction.DisconnectDrive -> disconnectDrive()

            AutoBackupAction.BackupToDrive -> showDriveDialog(DriveDialog.BackupPassphrase)

            is AutoBackupAction.RestoreFromDrive -> showDriveDialog(DriveDialog.RestorePassphrase(action.backup))

            is AutoBackupAction.SubmitDrivePassphrase -> submitDrivePassphrase(action.passphrase)

            AutoBackupAction.DismissDriveDialog -> showDriveDialog(null)

            AutoBackupAction.ToggleDriveAuto -> toggleDriveAuto()

            is AutoBackupAction.SetDriveWifiOnly -> {
                cloudBackupRepository.setAutoBackupWifiOnly(action.wifiOnly)
                refreshDriveAuto()
            }

            is AutoBackupAction.DriveTokenReceived -> driveTokenReceived(action.token)
        }
    }

    private suspend fun refreshBackups() {
        val backups = autoBackupRepository.getBackups()
        _state.update { it.copy(backups = backups) }
    }

    private fun backupNow() {
        if (_state.value.isBackingUp) return
        _state.update { it.copy(isBackingUp = true) }
        viewModelScope.launch {
            val result = autoBackupRepository.backupNow(BackupKind.MANUAL)
            _state.update { it.copy(isBackingUp = false) }
            val message = when (result) {
                AutoBackupResult.SUCCESS -> Res.string.backup_success
                AutoBackupResult.FOLDER_UNAVAILABLE -> Res.string.auto_backup_folder_unavailable
                AutoBackupResult.FAILED, AutoBackupResult.SKIPPED -> Res.string.backup_failed
            }
            analyticsRepository.logEvent(
                if (result == AutoBackupResult.SUCCESS) AnalyticsEvents.BACKUP_COMPLETED else AnalyticsEvents.AUTO_BACKUP_FAILED,
                mapOf(AnalyticsParams.SOURCE to "manual"),
            )
            _event.send(AutoBackupEvent.ShowMessage(message))
        }
    }

    private fun folderSelected(treeUri: String?) {
        if (treeUri == null) return
        viewModelScope.launch {
            if (!autoBackupRepository.setFolder(treeUri)) {
                _event.send(AutoBackupEvent.ShowMessage(Res.string.auto_backup_folder_error))
            }
        }
    }

    private fun toggleEnabled() {
        val settings = _state.value.settings ?: return
        viewModelScope.launch {
            if (settings.isEnabled) {
                autoBackupRepository.setEnabled(false)
                autoBackupScheduler.cancel()
                analyticsRepository.logEvent(AnalyticsEvents.AUTO_BACKUP_DISABLED, emptyMap())
            } else {
                autoBackupRepository.setEnabled(true)
                // The first periodic run starts right away (when the battery and storage allow),
                // so turning this on gives a fresh backup without waiting a whole period.
                autoBackupScheduler.schedule(settings.frequency, replaceExisting = true)
                analyticsRepository.logEvent(
                    AnalyticsEvents.AUTO_BACKUP_ENABLED,
                    mapOf(AnalyticsParams.FREQUENCY to settings.frequency.name.lowercase()),
                )
            }
        }
    }

    private fun selectFrequency(frequency: AutoBackupFrequency) {
        val settings = _state.value.settings ?: return
        if (settings.frequency == frequency) return
        viewModelScope.launch {
            autoBackupRepository.setFrequency(frequency)
            if (settings.isEnabled) autoBackupScheduler.schedule(frequency, replaceExisting = true)
        }
    }

    private fun share(passphrase: String) {
        val backup: BackupFile = _state.value.shareCandidate ?: return
        if (_state.value.isPreparingShare) return
        _state.update { it.copy(shareCandidate = null, isPreparingShare = true) }
        viewModelScope.launch {
            val uri = autoBackupRepository.prepareShare(backup, passphrase.ifEmpty { null })
            _state.update { it.copy(isPreparingShare = false) }
            _event.send(
                if (uri != null) AutoBackupEvent.ShareFile(uri) else AutoBackupEvent.ShowMessage(Res.string.share_backup_failed),
            )
        }
    }

    // region Google Drive

    private fun updateDrive(transform: (DriveState) -> DriveState) {
        _state.update { it.copy(drive = transform(it.drive)) }
    }

    private fun refreshDriveAuto() {
        updateDrive { it.copy(auto = cloudBackupRepository.autoBackupState()) }
    }

    private fun toggleDriveAuto() {
        if (_state.value.drive.auto.isEnabled) {
            cloudBackupRepository.disableAutoBackup()
            refreshDriveAuto()
        } else {
            showDriveDialog(DriveDialog.AutoPassphrase)
        }
    }

    private fun showDriveDialog(dialog: DriveDialog?) {
        if (dialog != null && _state.value.drive.isBusy) return
        updateDrive { it.copy(dialog = dialog) }
    }

    private fun submitDrivePassphrase(passphrase: String) {
        // Drive backups are always protected: the built-in key is public.
        if (passphrase.isEmpty()) return
        val op = when (val dialog = _state.value.drive.dialog) {
            DriveDialog.BackupPassphrase -> DriveOp.Backup(passphrase)

            DriveDialog.AutoPassphrase -> {
                // Save it for the scheduled uploads, and upload once now so a typo or a Google problem shows up today.
                cloudBackupRepository.enableAutoBackup(passphrase, wifiOnly = _state.value.drive.auto.wifiOnly)
                refreshDriveAuto()
                DriveOp.Backup(passphrase)
            }

            is DriveDialog.RestorePassphrase -> DriveOp.Restore(dialog.backup, passphrase)

            null -> return
        }
        updateDrive { it.copy(dialog = null) }
        startDriveOp(op)
    }

    /** Every Drive call starts with a fresh access token: they last about an hour. */
    private fun startDriveOp(op: DriveOp) {
        if (_state.value.drive.isBusy) return
        pendingDriveOp = op
        updateDrive { it.copy(isBusy = true) }
        sendEvent(AutoBackupEvent.RequestDriveToken)
    }

    private fun driveTokenReceived(token: String?) {
        val op = pendingDriveOp ?: return
        pendingDriveOp = null
        if (token == null) {
            updateDrive { it.copy(isBusy = false) }
            refreshDriveAuto()
            if (!(op is DriveOp.Connect && op.silent)) sendEvent(AutoBackupEvent.ShowMessage(Res.string.drive_sign_in_failed))
            return
        }
        cloudBackupRepository.setAccessToken(token)
        viewModelScope.launch {
            try {
                runDriveOp(op)
            } finally {
                updateDrive { it.copy(isBusy = false) }
            }
        }
    }

    private suspend fun runDriveOp(op: DriveOp) {
        when (op) {
            is DriveOp.Connect -> refreshDriveBackups(announceFailure = !op.silent)

            is DriveOp.Backup -> when (val result = cloudBackupRepository.backup(op.passphrase)) {
                is Resource.Success -> {
                    _event.send(AutoBackupEvent.ShowMessage(Res.string.drive_backup_success))
                    refreshDriveBackups(announceFailure = false)
                }

                is Resource.Error -> _event.send(AutoBackupEvent.ShowMessage(result.exception.driveMessage()))
            }

            is DriveOp.Restore -> when (val result = cloudBackupRepository.restore(op.backup.id, op.passphrase)) {
                is Resource.Success -> _event.send(AutoBackupEvent.RestartApp)

                is Resource.Error -> {
                    // A wrong passphrase: let the user try again with the same backup.
                    if ((result.exception as? BackupException)?.reason == BackupException.Reason.WRONG_PASSPHRASE) {
                        updateDrive { it.copy(dialog = DriveDialog.RestorePassphrase(op.backup)) }
                    }
                    _event.send(AutoBackupEvent.ShowMessage(result.exception.driveMessage()))
                }
            }
        }
    }

    private suspend fun refreshDriveBackups(announceFailure: Boolean) {
        when (val result = cloudBackupRepository.list()) {
            is Resource.Success -> {
                cloudBackupRepository.setRemembered(true)
                refreshDriveAuto()
                updateDrive { it.copy(isConnected = true, backups = result.data) }
            }

            is Resource.Error -> if (announceFailure) _event.send(AutoBackupEvent.ShowMessage(result.exception.driveMessage()))
        }
    }

    private fun disconnectDrive() {
        pendingDriveOp = null
        cloudBackupRepository.setAccessToken(null)
        cloudBackupRepository.setRemembered(false)
        updateDrive { DriveState() }
    }

    private fun Exception.driveMessage(): StringResource = when (this) {
        is BackupException -> when (reason) {
            BackupException.Reason.WRONG_PASSPHRASE, BackupException.Reason.PASSPHRASE_REQUIRED -> Res.string.restore_wrong_passphrase
            BackupException.Reason.INVALID_FILE -> Res.string.restore_invalid_file
            BackupException.Reason.NEWER_VERSION -> Res.string.restore_newer_version
            BackupException.Reason.IO -> Res.string.drive_failed
        }

        is CloudBackupException -> when (reason) {
            CloudBackupException.Reason.SIGN_IN_REQUIRED -> Res.string.drive_sign_in_failed
            CloudBackupException.Reason.STORAGE_FULL -> Res.string.drive_storage_full
            CloudBackupException.Reason.NETWORK -> Res.string.drive_network
            CloudBackupException.Reason.FAILED -> Res.string.drive_failed
        }

        else -> Res.string.drive_failed
    }

    // endregion

    private fun sendEvent(event: AutoBackupEvent) {
        viewModelScope.launch { _event.send(event) }
    }
}
