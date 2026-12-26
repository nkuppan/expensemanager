package com.naveenapps.expensemanager.feature.settings.autobackup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonSize
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmCardVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmProgress
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSegmented
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingItem
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmSwitch
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.AutoBackupError
import com.naveenapps.expensemanager.core.model.AutoBackupFrequency
import com.naveenapps.expensemanager.core.model.AutoBackupSettings
import com.naveenapps.expensemanager.core.model.nextAutoBackupAt
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_daily
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_folder
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_folder_unavailable
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_info
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_monthly
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_next
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_next_soon
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_now
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_subtitle
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_weekly
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_write_failed
import com.naveenapps.expensemanager.feature.settings.resources.backup_and_restore
import com.naveenapps.expensemanager.feature.settings.resources.backup_folder_change
import com.naveenapps.expensemanager.feature.settings.resources.backup_folder_choose
import com.naveenapps.expensemanager.feature.settings.resources.backup_folder_inside_app
import com.naveenapps.expensemanager.feature.settings.resources.backup_last
import com.naveenapps.expensemanager.feature.settings.resources.backup_status_failed
import com.naveenapps.expensemanager.feature.settings.resources.backup_status_none
import com.naveenapps.expensemanager.feature.settings.resources.backup_status_none_message
import com.naveenapps.expensemanager.feature.settings.resources.backup_status_ok
import com.naveenapps.expensemanager.feature.settings.resources.no_file_picker
import com.naveenapps.expensemanager.feature.settings.resources.recent_backups
import com.naveenapps.expensemanager.feature.settings.resources.restore
import com.naveenapps.expensemanager.feature.settings.resources.restore_setting_message
import com.naveenapps.expensemanager.feature.settings.resources.share_action
import com.naveenapps.expensemanager.feature.settings.resources.share_backup
import com.naveenapps.expensemanager.feature.settings.resources.share_backup_message
import com.naveenapps.expensemanager.feature.settings.restore.rememberRestartApp
import kotlin.time.Clock
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The system folder picker (Android); null where backups have a fixed folder (iOS, design D2). */
@Composable
internal expect fun rememberBackupFolderPicker(onPicked: (treeUri: String?) -> Unit): (() -> Boolean)?

/** Shares a backup file (Android: content URI and chooser; iOS: the share sheet). */
@Composable
internal expect fun rememberShareBackup(): (uri: String) -> Unit

/** Asks Google for Drive access (Android); answers "no token" where there's no Drive (iOS). */
@Composable
internal expect fun rememberDriveTokenRequest(onAction: (AutoBackupAction) -> Unit): () -> Unit

/** Drive's dialogs (Android); nothing on iOS (no cloud backup in v1, decided 25 Dec). */
@Composable
internal expect fun DriveDialogsSlot(state: AutoBackupState, formatTime: (Long) -> String, onAction: (AutoBackupAction) -> Unit)

/** Drive's section of the Backup page when Drive is available (Android); nothing on iOS. */
@Composable
internal expect fun DriveSectionSlot(state: AutoBackupState, localAutoEnabled: Boolean, formatTime: (Long) -> String, onAction: (AutoBackupAction) -> Unit)

/**
 * The Backup page, shared since OpenSpec change add-ios-auto-backup: status and "Back up now",
 * the folder (Android), automatic backups, recent backups with sharing, Drive (Android) and Restore.
 */
@Composable
fun AutoBackupScreen(
    viewModel: AutoBackupViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Registered from Compose so the result survives Activity recreation.
    val pickFolder = rememberBackupFolderPicker { uri ->
        viewModel.processAction(AutoBackupAction.FolderSelected(uri))
    }
    val shareBackup = rememberShareBackup()
    val requestDriveToken = rememberDriveTokenRequest(viewModel::processAction)
    val restartApp = rememberRestartApp()

    fun showMessage(messageResId: StringResource) {
        coroutineScope.launch { snackbarHostState.showSnackbar(getString(messageResId)) }
    }

    ObserveAsEvents(viewModel.event) {
        when (it) {
            AutoBackupEvent.PickFolder -> if (pickFolder?.invoke() != true) showMessage(Res.string.no_file_picker)
            is AutoBackupEvent.ShareFile -> shareBackup(it.uri)
            is AutoBackupEvent.ShowMessage -> showMessage(it.messageResId)
            AutoBackupEvent.RequestDriveToken -> requestDriveToken()
            AutoBackupEvent.RestartApp -> restartApp()
        }
    }

    AutoBackupContent(
        state = state,
        canChooseFolder = pickFolder != null,
        onAction = viewModel::processAction,
        snackbarHostState = snackbarHostState,
    )
}

/** How many backups the Backup page lists; Restore lists them all. */
private const val RECENT_BACKUPS = 10

@Composable
private fun AutoBackupContent(
    state: AutoBackupState,
    canChooseFolder: Boolean,
    onAction: (AutoBackupAction) -> Unit,
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
) {
    state.shareCandidate?.let {
        PassphraseDialog(
            title = stringResource(Res.string.share_backup),
            message = stringResource(Res.string.share_backup_message),
            confirmLabel = stringResource(Res.string.share_action),
            isRequired = false,
            onSubmit = { passphrase -> onAction(AutoBackupAction.SubmitSharePassphrase(passphrase)) },
            onDismiss = { onAction(AutoBackupAction.DismissShare) },
        )
    }

    val formatTime = rememberBackupTimeFormatter()
    DriveDialogsSlot(state = state, formatTime = formatTime, onAction = onAction)

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = { onAction(AutoBackupAction.ClosePage) },
                title = stringResource(Res.string.backup_and_restore),
            )
        },
    ) { innerPadding ->
        val settings = state.settings ?: return@EmScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            Spacer(modifier = Modifier.height(0.dp))

            BackupStatusCard(
                settings = settings,
                isBackingUp = state.isBackingUp,
                formatTime = formatTime,
                onBackupNow = { onAction(AutoBackupAction.BackupNow) },
            )

            if (canChooseFolder) {
                BackupFolderCard(settings = settings, onChange = { onAction(AutoBackupAction.ChooseFolder) })
            }

            AutoBackupCard(
                settings = settings,
                formatTime = formatTime,
                onToggle = { onAction(AutoBackupAction.ToggleEnabled) },
                onSelectFrequency = { onAction(AutoBackupAction.SelectFrequency(it)) },
            )

            BackupSectionHeader(text = stringResource(Res.string.recent_backups))
            BackupCard {
                if (state.isPreparingShare) EmProgress(progress = null)
                val recent = state.backups.take(RECENT_BACKUPS)
                if (recent.isEmpty()) EmptyBackupsText()
                recent.forEachIndexed { index, backup ->
                    if (index > 0) EmDivider(modifier = Modifier.padding(start = 74.dp))
                    BackupFileRow(backup = backup, formatTime = formatTime) {
                        EmIconButton(
                            icon = Icons.Outlined.IosShare,
                            contentDescription = stringResource(Res.string.share_backup),
                            onClick = { onAction(AutoBackupAction.Share(backup)) },
                            enabled = !state.isPreparingShare,
                        )
                    }
                }
            }

            DriveSectionSlot(state = state, localAutoEnabled = settings.isEnabled, formatTime = formatTime, onAction = onAction)

            BackupCard {
                EmSettingItem(
                    icon = Icons.Outlined.Restore,
                    title = stringResource(Res.string.restore),
                    supporting = stringResource(Res.string.restore_setting_message),
                    onClick = { onAction(AutoBackupAction.OpenRestore) },
                )
            }

            AboutBackups()

            Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
        }
    }
}

/** "Your data is backed up" / "No backup yet" / "Last backup failed", with Back up now. */
@Composable
private fun BackupStatusCard(
    settings: AutoBackupSettings,
    isBackingUp: Boolean,
    formatTime: (Long) -> String,
    onBackupNow: () -> Unit,
) {
    val error = settings.lastError
    val last = settings.lastBackupAt
    val content = if (error != null) EmTheme.colors.scheme.onErrorContainer else EmTheme.colors.scheme.onPrimaryContainer
    EmCard(
        modifier = Modifier.fillMaxWidth(),
        variant = if (error != null) EmCardVariant.Error else EmCardVariant.Highlight,
    ) {
        Column(
            modifier = Modifier.padding(EmTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xl),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
            ) {
                CircleIcon(
                    icon = when {
                        error != null -> Icons.Outlined.CloudOff
                        last != null -> Icons.Outlined.CloudDone
                        else -> Icons.Outlined.CloudQueue
                    },
                    background = content.tint(),
                    tint = content,
                )
                Column(modifier = Modifier.weight(1f)) {
                    EmText(
                        text = stringResource(
                            when {
                                error != null -> Res.string.backup_status_failed
                                last != null -> Res.string.backup_status_ok
                                else -> Res.string.backup_status_none
                            },
                        ),
                        role = EmTextRole.SectionTitle,
                    )
                    EmText(
                        text = when {
                            error != null -> stringResource(error.messageResId())
                            last != null -> stringResource(Res.string.backup_last, formatTime(last))
                            else -> stringResource(Res.string.backup_status_none_message)
                        },
                        color = content,
                    )
                }
            }
            EmButton(
                text = stringResource(Res.string.auto_backup_now),
                onClick = onBackupNow,
                size = EmButtonSize.Large,
                leadingIcon = Icons.Outlined.CloudUpload,
                loading = isBackingUp,
            )
        }
    }
}

@Composable
private fun BackupFolderCard(settings: AutoBackupSettings, onChange: () -> Unit) {
    BackupCard {
        Row(
            modifier = Modifier.padding(
                start = EmTheme.spacing.xl,
                end = EmTheme.spacing.sm,
                top = EmTheme.spacing.lg,
                bottom = EmTheme.spacing.lg,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            EmIcon(
                icon = Icons.Outlined.Folder,
                contentDescription = null,
                tint = EmTheme.colors.scheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
                EmText(
                    text = stringResource(Res.string.auto_backup_folder),
                )
                EmText(
                    text = if (settings.folderUri != null) {
                        settings.folderName ?: stringResource(Res.string.auto_backup_folder)
                    } else {
                        stringResource(Res.string.backup_folder_inside_app)
                    },
                    color = EmTextColor.Supporting,
                )
            }
            EmButton(
                text = stringResource(
                    if (settings.folderUri != null) Res.string.backup_folder_change else Res.string.backup_folder_choose,
                ),
                onClick = onChange,
                variant = EmButtonVariant.Tertiary,
            )
        }
    }
}

@Composable
private fun AutoBackupCard(
    settings: AutoBackupSettings,
    formatTime: (Long) -> String,
    onToggle: () -> Unit,
    onSelectFrequency: (AutoBackupFrequency) -> Unit,
) {
    BackupCard {
        Column(
            modifier = Modifier.padding(EmTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
            ) {
                EmIcon(
                    icon = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = EmTheme.colors.scheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    EmText(
                        text = stringResource(Res.string.auto_backup),
                    )
                    EmText(
                        text = stringResource(Res.string.auto_backup_subtitle),
                        color = EmTextColor.Supporting,
                    )
                }
                EmSwitch(checked = settings.isEnabled, onCheckedChange = { onToggle() })
            }
            val frequencies = AutoBackupFrequency.entries
            EmSegmented(
                options = frequencies.map { stringResource(it.labelResId()) },
                selectedIndex = frequencies.indexOf(settings.frequency),
                onSelect = { onSelectFrequency(frequencies[it]) },
            )
            if (settings.isEnabled) {
                val next = settings.nextAutoBackupAt(Clock.System.now().toEpochMilliseconds())
                EmText(
                    text = if (next != null) {
                        stringResource(Res.string.auto_backup_next, formatTime(next))
                    } else {
                        stringResource(Res.string.auto_backup_next_soon)
                    },
                    color = EmTextColor.Supporting,
                )
            }
        }
    }
}

/** What gets kept and how it's protected, so nobody is surprised by deleted or readable files. */
@Composable
private fun AboutBackups() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
    ) {
        EmIcon(
            icon = Icons.Outlined.Info,
            contentDescription = null,
            size = EmTheme.icons.md,
            tint = EmTheme.colors.scheme.onSurfaceVariant,
        )
        EmText(
            text = stringResource(Res.string.auto_backup_info, AutoBackupRepository.KEEP_LAST_BACKUPS),
            role = EmTextRole.Supporting,
            color = EmTextColor.Supporting,
        )
    }
}

private fun AutoBackupError.messageResId(): StringResource = when (this) {
    AutoBackupError.FOLDER_UNAVAILABLE -> Res.string.auto_backup_folder_unavailable
    AutoBackupError.WRITE_FAILED -> Res.string.auto_backup_write_failed
}

internal fun AutoBackupFrequency.labelResId(): StringResource = when (this) {
    AutoBackupFrequency.DAILY -> Res.string.auto_backup_daily
    AutoBackupFrequency.WEEKLY -> Res.string.auto_backup_weekly
    AutoBackupFrequency.MONTHLY -> Res.string.auto_backup_monthly
}
