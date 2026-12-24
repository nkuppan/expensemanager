package com.naveenapps.expensemanager.feature.export

import com.naveenapps.expensemanager.core.model.ExportData

sealed class ExportEvent {

    data object Error : ExportEvent()

    data object CreateFile : ExportEvent()

    data class FileExported(
        val exportData: ExportData,
    ) : ExportEvent()
}
