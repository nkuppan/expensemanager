package com.naveenapps.expensemanager.core.data.repository.export

import android.content.Context
import android.util.Log
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Transaction
import kotlin.time.Clock

class CsvExportStrategy(
    context: Context,
    clock: Clock = Clock.System,
) : BaseExportStrategy(context, clock) {

    override fun getFileType(): ExportFileType = ExportFileType.CSV

    override fun export(uri: String?, transactions: List<Transaction>): Resource<ExportData> = kotlin.runCatching {
        val fileUri = generateFile(getFileName(), uri) { output ->
            val report = ExportReportBuilder(AndroidExportText(context)).build(transactions, clock.now())
            output.write(CsvWriter.encode(report))
        }
        Resource.Success(fileUri)
    }.onFailure {
        Log.e("CsvExportStrategy", it.localizedMessage ?: "")
    }.getOrNull() ?: Resource.Error(Exception())
}
