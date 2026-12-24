package com.naveenapps.expensemanager.feature.settings.autobackup

import android.text.format.Formatter
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonSize
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmIconTile
import com.naveenapps.expensemanager.core.designsystem.em.EmListItem
import com.naveenapps.expensemanager.core.designsystem.em.EmProgress
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingItem
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingTrailing
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.feature.settings.R

/** How many Drive backups the Backup page lists. */
private const val RECENT_DRIVE_BACKUPS = 5

/** The optional Google Drive section: connect, back up now, and restore from a Drive backup. */
@Composable
internal fun DriveBackupSection(
    state: DriveState,
    /** The local Automatic backup schedule is on: scheduled Drive uploads follow it. */
    localAutoEnabled: Boolean,
    formatTime: (Long) -> String,
    onAction: (AutoBackupAction) -> Unit,
) {
    BackupSectionHeader(text = stringResource(R.string.drive_backup_title))
    BackupCard {
        if (state.isBusy) EmProgress(progress = null)
        if (!state.isConnected) {
            EmSettingItem(
                icon = Icons.Outlined.CloudQueue,
                title = stringResource(R.string.drive_connect),
                supporting = stringResource(R.string.drive_backup_subtitle),
                onClick = if (state.isBusy) {
                    null
                } else {
                    { onAction(AutoBackupAction.ConnectDrive) }
                },
            )
        } else {
            EmSettingItem(
                icon = Icons.Outlined.CloudUpload,
                title = stringResource(R.string.drive_backup_now),
                supporting = stringResource(R.string.drive_backup_now_message),
                onClick = if (state.isBusy) {
                    null
                } else {
                    { onAction(AutoBackupAction.BackupToDrive) }
                },
            )
            EmDivider(modifier = Modifier.padding(start = 74.dp))
            EmSettingItem(
                icon = Icons.Outlined.Schedule,
                title = stringResource(R.string.drive_auto_title),
                supporting = when {
                    state.auto.needsSignIn -> stringResource(R.string.drive_auto_reconnect)

                    state.auto.isEnabled && !localAutoEnabled -> stringResource(R.string.drive_auto_needs_local)

                    else -> state.auto.lastBackupAt?.takeIf { state.auto.isEnabled }
                        ?.let { stringResource(R.string.drive_auto_last, formatTime(it)) }
                        ?: stringResource(R.string.drive_auto_subtitle)
                },
                trailing = EmSettingTrailing.Toggle(
                    checked = state.auto.isEnabled,
                    onCheckedChange = { onAction(AutoBackupAction.ToggleDriveAuto) },
                ),
                enabled = !state.isBusy,
            )
            if (state.auto.isEnabled) {
                EmDivider(modifier = Modifier.padding(start = 74.dp))
                EmSettingItem(
                    icon = Icons.Outlined.Wifi,
                    title = stringResource(R.string.drive_auto_wifi),
                    trailing = EmSettingTrailing.Toggle(
                        checked = state.auto.wifiOnly,
                        onCheckedChange = { onAction(AutoBackupAction.SetDriveWifiOnly(it)) },
                    ),
                )
            }
            if (state.backups.isEmpty()) {
                EmText(
                    text = stringResource(R.string.drive_no_backups),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(EmTheme.spacing.xl),
                    color = EmTextColor.Supporting,
                )
            }
            state.backups.take(RECENT_DRIVE_BACKUPS).forEach { backup ->
                EmDivider(modifier = Modifier.padding(start = 74.dp))
                EmListItem(
                    title = formatTime(backup.createdAt),
                    supporting = stringResource(
                        R.string.drive_backup_details,
                        Formatter.formatShortFileSize(LocalContext.current, backup.sizeBytes),
                    ),
                    leading = { EmIconTile(icon = Icons.Outlined.CloudQueue) },
                    trailing = {
                        EmButton(
                            text = stringResource(R.string.drive_restore),
                            onClick = { onAction(AutoBackupAction.RestoreFromDrive(backup)) },
                            variant = EmButtonVariant.Secondary,
                            size = EmButtonSize.Small,
                            enabled = !state.isBusy,
                        )
                    },
                )
            }
            EmDivider(modifier = Modifier.padding(start = 74.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EmTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmButton(
                    text = stringResource(R.string.drive_disconnect),
                    onClick = { onAction(AutoBackupAction.DisconnectDrive) },
                    variant = EmButtonVariant.Tertiary,
                )
                EmText(
                    text = stringResource(R.string.drive_connected_note),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = EmTheme.spacing.sm),
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Supporting,
                )
            }
        }
    }
}

@Composable
internal fun DriveDialogs(
    dialog: DriveDialog?,
    formatTime: (Long) -> String,
    onAction: (AutoBackupAction) -> Unit,
) {
    when (dialog) {
        null -> Unit

        DriveDialog.BackupPassphrase -> PassphraseDialog(
            title = stringResource(R.string.drive_passphrase_title),
            message = stringResource(R.string.drive_passphrase_message),
            confirmLabel = stringResource(R.string.drive_backup_action),
            isRequired = true,
            onSubmit = { onAction(AutoBackupAction.SubmitDrivePassphrase(it)) },
            onDismiss = { onAction(AutoBackupAction.DismissDriveDialog) },
            confirm = true,
        )

        DriveDialog.AutoPassphrase -> PassphraseDialog(
            title = stringResource(R.string.drive_auto_passphrase_title),
            message = stringResource(R.string.drive_auto_passphrase_message),
            confirmLabel = stringResource(R.string.drive_auto_turn_on),
            isRequired = true,
            onSubmit = { onAction(AutoBackupAction.SubmitDrivePassphrase(it)) },
            onDismiss = { onAction(AutoBackupAction.DismissDriveDialog) },
            confirm = true,
        )

        is DriveDialog.RestorePassphrase -> PassphraseDialog(
            title = stringResource(R.string.drive_restore),
            message = stringResource(R.string.drive_restore_message, formatTime(dialog.backup.createdAt)),
            confirmLabel = stringResource(R.string.drive_restore),
            isRequired = true,
            onSubmit = { onAction(AutoBackupAction.SubmitDrivePassphrase(it)) },
            onDismiss = { onAction(AutoBackupAction.DismissDriveDialog) },
        )
    }
}
