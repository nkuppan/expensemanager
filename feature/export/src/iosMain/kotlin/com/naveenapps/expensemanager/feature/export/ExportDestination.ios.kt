package com.naveenapps.expensemanager.feature.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.repository.ShareRepository
import org.koin.compose.koinInject

/**
 * No "save as" picker on iOS: the export is written to the app's cache and shared at once; the
 * share sheet has "Save to Files" (OpenSpec change add-ios-export, design D1).
 */
@Composable
internal actual fun rememberExportDestination(): ExportDestination {
    val shareRepository = koinInject<ShareRepository>()
    return remember(shareRepository) {
        object : ExportDestination {
            override fun pick(fileType: ExportFileType, onPicked: (uri: String) -> Unit, onNoPicker: () -> Unit) = onNoPicker()

            override fun share(exportData: ExportData) = shareRepository.share(exportData.filePath)
        }
    }
}
