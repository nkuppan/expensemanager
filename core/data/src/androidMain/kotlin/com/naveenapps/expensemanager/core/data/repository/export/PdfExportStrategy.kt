package com.naveenapps.expensemanager.core.data.repository.export

import android.content.Context
import android.util.Log
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Transaction
import kotlin.time.Clock

class PdfExportStrategy(
    context: Context,
    clock: Clock = Clock.System,
) : BaseExportStrategy(context, clock) {

    override fun getFileType(): ExportFileType = ExportFileType.PDF

    override fun export(uri: String?, transactions: List<Transaction>): Resource<ExportData> = kotlin.runCatching {
        val fileUri = generateFile(getFileName(), uri) { output ->
            val report = ExportReportBuilder(AndroidExportText(context)).build(transactions, clock.now())
            val renderer = AndroidPdfRenderer()
            renderer.write(PdfLayout(renderer.measurer).layout(report), output)
        }
        Resource.Success(fileUri)
    }.onFailure {
        Log.e("PdfExportStrategy", it.localizedMessage ?: "")
    }.getOrNull() ?: Resource.Error(Exception())
}
