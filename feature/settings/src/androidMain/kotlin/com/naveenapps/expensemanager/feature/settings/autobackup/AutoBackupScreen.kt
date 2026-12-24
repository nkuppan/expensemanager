package com.naveenapps.expensemanager.feature.settings.autobackup

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.Scope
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
import com.naveenapps.expensemanager.core.repository.CloudBackupRepository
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
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AutoBackupScreen(
    viewModel: AutoBackupViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val shareTitle = stringResource(Res.string.share_backup)

    // Registered from Compose so the result survives Activity recreation.
    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        viewModel.processAction(AutoBackupAction.FolderSelected(uri?.toString()))
    }

    // Google's answer to the Drive access dialog (shown only the first time).
    val driveAuthLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val token = try {
            Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result.data).accessToken
        } catch (e: Exception) {
            Log.w(DRIVE_LOG_TAG, "Drive authorization result failed: ${e.javaClass.simpleName}: ${e.message}")
            null
        }
        viewModel.processAction(AutoBackupAction.DriveTokenReceived(token))
    }

    // authorize() answers on a later main-thread message. By then this composition may be gone (the
    // user left the page, the Activity was recreated) and its launcher unregistered, so the callbacks
    // read the latest launcher and ViewModel, and a launch that finds none registered is dropped.
    val currentDriveAuthLauncher by rememberUpdatedState(driveAuthLauncher)
    val currentOnAction by rememberUpdatedState(viewModel::processAction)

    fun requestDriveToken() {
        // Without Google Play services (some Huawei and de-Googled phones) there is no Drive: answer
        // "no token" at once, so a silent reconnect on opening the page ends quietly instead of
        // calling an API that isn't there.
        if (!context.isGoogleDriveAvailable()) {
            currentOnAction(AutoBackupAction.DriveTokenReceived(null))
            return
        }
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(CloudBackupRepository.DRIVE_APP_DATA_SCOPE)))
            .build()
        Identity.getAuthorizationClient(context).authorize(request)
            .addOnSuccessListener { result ->
                val pending = result.pendingIntent
                if (result.hasResolution() && pending != null) {
                    try {
                        currentDriveAuthLauncher.launch(IntentSenderRequest.Builder(pending.intentSender).build())
                    } catch (e: IllegalStateException) {
                        // The launcher was unregistered: the page is already gone, nothing to resume.
                        Log.w(DRIVE_LOG_TAG, "Drive authorization dialog skipped: ${e.message}")
                        currentOnAction(AutoBackupAction.DriveTokenReceived(null))
                    }
                } else {
                    currentOnAction(AutoBackupAction.DriveTokenReceived(result.accessToken))
                }
            }
            .addOnFailureListener {
                // Status 10 = DEVELOPER_ERROR: the OAuth client / SHA-1 / package name doesn't match this build.
                Log.w(DRIVE_LOG_TAG, "Drive authorize() failed: ${it.javaClass.simpleName}: ${it.message}")
                currentOnAction(AutoBackupAction.DriveTokenReceived(null))
            }
    }

    fun showMessage(messageResId: StringResource) {
        coroutineScope.launch { snackbarHostState.showSnackbar(getString(messageResId)) }
    }

    ObserveAsEvents(viewModel.event) {
        when (it) {
            AutoBackupEvent.PickFolder -> try {
                folderLauncher.launch(null)
            } catch (e: ActivityNotFoundException) {
                showMessage(Res.string.no_file_picker)
            }

            is AutoBackupEvent.ShareFile -> context.shareBackup(Uri.parse(it.uri), shareTitle)

            is AutoBackupEvent.ShowMessage -> showMessage(it.messageResId)

            AutoBackupEvent.RequestDriveToken -> requestDriveToken()

            AutoBackupEvent.RestartApp -> context.restartApp()
        }
    }

    AutoBackupContent(
        state = state,
        onAction = viewModel::processAction,
        snackbarHostState = snackbarHostState,
    )
}

/** Cold restart so the staged restore is swapped in before the database is opened. */
private fun Context.restartApp() {
    val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return
    startActivity(Intent.makeRestartActivityTask(launchIntent.component))
    Runtime.getRuntime().exit(0)
}

private fun Context.isGoogleDriveAvailable(): Boolean = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS

private fun Context.shareBackup(uri: Uri, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = BACKUP_MIME_TYPE
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(null, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        startActivity(Intent.createChooser(send, title))
    } catch (_: ActivityNotFoundException) {
        // Nothing can receive a file; ignore.
    }
}

private const val DRIVE_LOG_TAG = "DriveBackup"

private const val BACKUP_MIME_TYPE = "application/octet-stream"

/** How many backups the Backup page lists; Restore lists them all. */
private const val RECENT_BACKUPS = 10

@Composable
private fun AutoBackupContent(
    state: AutoBackupState,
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
    val isDriveAvailable = LocalContext.current.isGoogleDriveAvailable()
    DriveDialogs(dialog = state.drive.dialog, formatTime = formatTime, onAction = onAction)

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

            BackupFolderCard(settings = settings, onChange = { onAction(AutoBackupAction.ChooseFolder) })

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

            if (isDriveAvailable) {
                DriveBackupSection(
                    state = state.drive,
                    localAutoEnabled = settings.isEnabled,
                    formatTime = formatTime,
                    onAction = onAction,
                )
            }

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
                val next = settings.nextAutoBackupAt(System.currentTimeMillis())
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
