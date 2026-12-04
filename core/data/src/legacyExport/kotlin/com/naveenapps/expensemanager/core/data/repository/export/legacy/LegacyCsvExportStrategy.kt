package com.naveenapps.expensemanager.core.data.repository.export.legacy

import android.content.Context
import android.util.Log
import com.naveenapps.expensemanager.core.common.utils.localizedCategoryName
import com.naveenapps.expensemanager.core.common.utils.toCapitalize
import com.naveenapps.expensemanager.core.common.utils.toCompleteDate
import com.naveenapps.expensemanager.core.common.utils.toTimeAndMinutes
import com.naveenapps.expensemanager.core.data.R
import com.naveenapps.expensemanager.core.model.ExportData
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import com.opencsv.CSVWriter
import kotlin.time.Clock

/**
 * PINNED REFERENCE (OpenSpec change make-export-multiplatform, design D1): CsvExportStrategy as it was before
 * export moved to shared code, kept verbatim except for the package, the Legacy name and an
 * injected [Clock] (instead of Clock.System) so old and new output can be compared at the same
 * instant. Test-only; don't change it.
 */
internal class LegacyCsvExportStrategy(
    context: Context,
    private val clock: Clock,
) : LegacyBaseExportStrategy(context) {

    override fun getFileType(): ExportFileType = ExportFileType.CSV

    override fun export(uri: String?, transactions: List<Transaction>): Resource<ExportData> = kotlin.runCatching {
        val fileUri = generateFile(getFileName(), uri) { output ->
            val writer = CSVWriter(output.writer())
            val data = mutableListOf<Array<String>>()

            val totalIncome = transactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount.amount }
            val totalExpense = transactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount.amount }
            val now = clock.now()

            data.add(
                arrayOf(
                    context.getString(R.string.exported_on),
                    "${now.toCompleteDate()} ${now.toTimeAndMinutes()}",
                ),
            )
            data.add(
                arrayOf(
                    context.getString(R.string.total_transactions),
                    transactions.size.toString(),
                ),
            )
            data.add(
                arrayOf(
                    context.getString(R.string.total_income),
                    totalIncome.toTrimAmount(),
                ),
            )
            data.add(
                arrayOf(
                    context.getString(R.string.total_expense),
                    totalExpense.toTrimAmount(),
                ),
            )
            data.add(
                arrayOf(
                    context.getString(R.string.net_balance),
                    (totalIncome - totalExpense).toTrimAmount(),
                ),
            )
            data.add(arrayOf())

            data.add(
                arrayOf(
                    context.getString(R.string.date),
                    context.getString(R.string.time),
                    context.getString(R.string.transaction_type),
                    context.getString(R.string.category),
                    context.getString(R.string.category_type),
                    context.getString(R.string.from_account),
                    context.getString(R.string.account_type),
                    context.getString(R.string.to_account),
                    context.getString(R.string.amount),
                    context.getString(R.string.notes),
                ),
            )

            transactions.forEach { transaction ->
                val signedAmount = when (transaction.type) {
                    TransactionType.EXPENSE -> -transaction.amount.amount
                    else -> transaction.amount.amount
                }
                data.add(
                    arrayOf(
                        transaction.createdOn.toCompleteDate(),
                        transaction.createdOn.toTimeAndMinutes(),
                        transaction.type.toCapitalize(),
                        (
                            context.localizedCategoryName(transaction.category.defaultKey, transaction.category.name)
                            ).toCsvSafeText(),
                        transaction.category.type.toCapitalize(),
                        transaction.fromAccount.name.toCsvSafeText(),
                        transaction.fromAccount.type.toCapitalize(),
                        (transaction.toAccount?.name ?: "").toCsvSafeText(),
                        signedAmount.toTrimAmount(),
                        transaction.notes.toCsvSafeText(),
                    ),
                )
            }

            writer.writeAll(data)
            writer.close()
        }
        Resource.Success(fileUri)
    }.onFailure {
        Log.e("CsvExportStrategy", it.localizedMessage ?: "")
    }.getOrNull() ?: Resource.Error(Exception())
}
