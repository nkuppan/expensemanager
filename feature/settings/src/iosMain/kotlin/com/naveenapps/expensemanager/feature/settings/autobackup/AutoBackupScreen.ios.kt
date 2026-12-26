package com.naveenapps.expensemanager.feature.settings.autobackup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.naveenapps.expensemanager.core.repository.ShareRepository
import org.koin.compose.koinInject

/** iOS backups have a fixed folder in Files (OpenSpec change add-ios-auto-backup, design D2). */
@Composable
internal actual fun rememberBackupFolderPicker(onPicked: (treeUri: String?) -> Unit): (() -> Boolean)? = null

@Composable
internal actual fun rememberShareBackup(): (uri: String) -> Unit {
    val shareRepository = koinInject<ShareRepository>()
    return remember(shareRepository) { { path -> shareRepository.share(path) } }
}

/** No Drive on iOS in v1: any request answers "no token". */
@Composable
internal actual fun rememberDriveTokenRequest(onAction: (AutoBackupAction) -> Unit): () -> Unit = remember(onAction) { { onAction(AutoBackupAction.DriveTokenReceived(null)) } }

@Composable
internal actual fun DriveDialogsSlot(state: AutoBackupState, formatTime: (Long) -> String, onAction: (AutoBackupAction) -> Unit) = Unit

@Composable
internal actual fun DriveSectionSlot(
    state: AutoBackupState,
    localAutoEnabled: Boolean,
    formatTime: (Long) -> String,
    onAction: (AutoBackupAction) -> Unit,
) = Unit
