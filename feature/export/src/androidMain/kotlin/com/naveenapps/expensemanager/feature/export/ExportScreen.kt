package com.naveenapps.expensemanager.feature.export

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarResult
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.feature.export.resources.Res
import com.naveenapps.expensemanager.feature.export.resources.export_error_message
import com.naveenapps.expensemanager.feature.export.resources.export_success_message
import com.naveenapps.expensemanager.feature.export.resources.share
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

// The system file picker (Storage Access Framework) works on every supported API level and
// needs no storage permission. The old fallback wrote to the shared external storage root,
// which fails on Android 10+ where WRITE_EXTERNAL_STORAGE no longer applies.
private fun getFileCreateIntent(fileType: ExportFileType): Intent {
    val timestamp = System.currentTimeMillis()
    return Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        if (fileType == ExportFileType.PDF) {
            type = "application/pdf"
            putExtra(Intent.EXTRA_TITLE, "expense_manager_$timestamp.pdf")
        } else {
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, "expense_manager_$timestamp.csv")
        }
    }
}

@Composable
fun ExportScreen(
    viewModel: ExportViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::processAction
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { EmSnackbarHostState() }

    val shareWithUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, null))
        }
    }

    val fileCreatorIntent = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        it.data?.data?.also { uri ->
            onAction(ExportAction.StartExport(uri.toString()))
        }
    }

    // Set when there was no "save as" picker and the export went to the cache: share it as
    // soon as it's ready, since it isn't saved anywhere the user can see.
    var shareWhenExported by remember { mutableStateOf(false) }
    // The event collector keeps the first composition's lambdas, so read the file type fresh.
    val currentFileType by rememberUpdatedState(state.fileType)
    val startExport: () -> Unit = {
        launchFileCreator(fileCreatorIntent, currentFileType) {
            shareWhenExported = true
            onAction(ExportAction.StartExport(null))
        }
    }

    ObserveAsEvents(viewModel.event) { event ->
        when (event) {
            ExportEvent.CreateFile -> startExport()

            is ExportEvent.FileExported -> {
                val file = event.exportData.filePath?.let(::File)
                if (shareWhenExported && file != null) {
                    shareWhenExported = false
                    shareWithUri(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file))
                } else {
                    fileExportedProcess(coroutineScope, snackbarHostState, event, context, shareWithUri)
                }
            }

            ExportEvent.Error -> {
                shareWhenExported = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(message = getString(Res.string.export_error_message))
                }
            }
        }
    }

    ExportScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = onAction,
        onExportClick = startExport,
    )
}

/**
 * Opens the system "save as" picker. Some phones have no app for it (e.g. Samsung with the
 * system Files / DocumentsUI app disabled), which crashed with ActivityNotFoundException. Then
 * the file is exported to the app's cache instead and [onNoPicker] shares it right away, so the
 * user can still save it to Drive, email it or open it in another app.
 */
private fun launchFileCreator(
    fileCreatorIntent: ManagedActivityResultLauncher<Intent, ActivityResult>,
    fileType: ExportFileType,
    onNoPicker: () -> Unit,
) {
    try {
        fileCreatorIntent.launch(getFileCreateIntent(fileType))
    } catch (error: ActivityNotFoundException) {
        onNoPicker()
    }
}

private fun fileExportedProcess(
    coroutineScope: CoroutineScope,
    snackbarHostState: EmSnackbarHostState,
    event: ExportEvent.FileExported,
    context: Context,
    shareWithUri: (Uri?) -> Unit,
) {
    coroutineScope.launch {
        when (
            snackbarHostState.showSnackbar(
                message = getString(Res.string.export_success_message),
                actionLabel = getString(Res.string.share),
                withDismissAction = true,
            )
        ) {
            EmSnackbarResult.Dismissed -> Unit

            EmSnackbarResult.ActionPerformed -> {
                val uri = event.exportData.uri?.toUri()
                val file = event.exportData.filePath?.let(::File)
                when {
                    uri != null -> shareWithUri(uri)

                    file != null -> shareWithUri(
                        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file),
                    )
                }
            }
        }
    }
}
