package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.repository.ExportRepository
import kotlin.time.Clock
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.create
import platform.Foundation.writeToFile

/**
 * CSV and PDF exports on iOS (OpenSpec change add-ios-export): the shared report, `CsvWriter` and
 * `IosPdfRenderer`, written to the app's temporary `exports` folder and returned as a file path
 * for the share sheet. A picked location ([uri]) doesn't exist on iOS, so it's ignored.
 */
@OptIn(ExperimentalForeignApi::class)
class IosExportRepository(
    private val dispatchers: AppCoroutineDispatchers,
    private val textSource: ExportTextSource,
    private val clock: Clock = Clock.System,
) : ExportRepository {

    override suspend fun createCsvFile(uri: String?, transactions: List<Transaction>): Resource<ExportData> = export(ExportFileType.CSV, transactions) { report -> CsvWriter.encode(report) }

    override suspend fun createPdfFile(uri: String?, transactions: List<Transaction>): Resource<ExportData> = export(ExportFileType.PDF, transactions) { report -> IosPdfRenderer().render(report) }

    private suspend fun export(
        type: ExportFileType,
        transactions: List<Transaction>,
        encode: (ExportReport) -> ByteArray,
    ): Resource<ExportData> {
        val text = textSource.load()
        return withContext(dispatchers.io) {
            runCatching {
                val report = ExportReportBuilder(text).build(transactions, clock.now())
                val directory = NSTemporaryDirectory() + EXPORT_DIRECTORY
                NSFileManager.defaultManager.createDirectoryAtPath(directory, true, null, null)
                val path = "$directory/${exportFileName(type, clock)}"
                check(encode(report).writeTo(path)) { "Unable to write $path" }
                Resource.Success(ExportData(null, path)) as Resource<ExportData>
            }.getOrElse { Resource.Error(Exception(it)) }
        }
    }

    private fun ByteArray.writeTo(path: String): Boolean = usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong()).writeToFile(path, atomically = true)
    }

    private companion object {
        const val EXPORT_DIRECTORY = "exports"
    }
}
