package com.naveenapps.expensemanager.feature.export

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.ExportFileType
import java.io.File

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
internal actual fun rememberExportDestination(): ExportDestination {
    val context = LocalContext.current
    val holder = remember { PickedHolder() }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        it.data?.data?.also { uri -> holder.onPicked?.invoke(uri.toString()) }
    }
    return remember(context, launcher) {
        object : ExportDestination {
            /**
             * Opens the system "save as" picker. Some phones have no app for it (e.g. Samsung with
             * the system Files / DocumentsUI app disabled), which crashed with
             * ActivityNotFoundException. Then the file is exported to the app's cache instead and
             * shared right away, so the user can still save it to Drive, email it or open it.
             */
            override fun pick(fileType: ExportFileType, onPicked: (uri: String) -> Unit, onNoPicker: () -> Unit) {
                holder.onPicked = onPicked
                try {
                    launcher.launch(getFileCreateIntent(fileType))
                } catch (error: ActivityNotFoundException) {
                    onNoPicker()
                }
            }

            override fun share(exportData: ExportData) {
                val uri = exportData.uri?.toUri()
                    ?: exportData.filePath?.let { context.fileProviderUri(File(it)) }
                    ?: return
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "*/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, null))
            }
        }
    }
}

private class PickedHolder {
    var onPicked: ((String) -> Unit)? = null
}

private fun Context.fileProviderUri(file: File): Uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
