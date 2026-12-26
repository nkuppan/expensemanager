package com.naveenapps.expensemanager.feature.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.naveenapps.expensemanager.core.designsystem.em.EmSnackbarResult
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.feature.export.resources.Res
import com.naveenapps.expensemanager.feature.export.resources.export_error_message
import com.naveenapps.expensemanager.feature.export.resources.export_success_message
import com.naveenapps.expensemanager.feature.export.resources.share
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

/**
 * Where an export goes, per platform (OpenSpec change add-ios-export). Android: the system "save
 * as" picker (Storage Access Framework), and the share sheet through its FileProvider. iOS: no
 * picker; the file is written to the app's cache and handed to the share sheet, which has "Save
 * to Files".
 */
internal interface ExportDestination {
    /** Asks where to save a [fileType] export: [onPicked] with the picked location, or [onNoPicker]. */
    fun pick(fileType: ExportFileType, onPicked: (uri: String) -> Unit, onNoPicker: () -> Unit)

    /** Opens the share sheet for a written export. */
    fun share(exportData: ExportData)
}

@Composable
internal expect fun rememberExportDestination(): ExportDestination

@Composable
fun ExportScreen(
    viewModel: ExportViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onAction = viewModel::processAction
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val destination = rememberExportDestination()

    // Set when there was no "save as" picker and the export went to the cache: share it as
    // soon as it's ready, since it isn't saved anywhere the user can see.
    var shareWhenExported by remember { mutableStateOf(false) }
    // The event collector keeps the first composition's lambdas, so read the file type fresh.
    val currentFileType by rememberUpdatedState(state.fileType)
    val startExport: () -> Unit = {
        destination.pick(
            fileType = currentFileType,
            onPicked = { uri -> onAction(ExportAction.StartExport(uri)) },
            onNoPicker = {
                shareWhenExported = true
                onAction(ExportAction.StartExport(null))
            },
        )
    }

    ObserveAsEvents(viewModel.event) { event ->
        when (event) {
            ExportEvent.CreateFile -> startExport()

            is ExportEvent.FileExported -> {
                if (shareWhenExported && event.exportData.filePath != null) {
                    shareWhenExported = false
                    destination.share(event.exportData)
                } else {
                    coroutineScope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = getString(Res.string.export_success_message),
                            actionLabel = getString(Res.string.share),
                            withDismissAction = true,
                        )
                        if (result == EmSnackbarResult.ActionPerformed) destination.share(event.exportData)
                    }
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
