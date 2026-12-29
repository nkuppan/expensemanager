package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.time.Clock
import kotlin.time.Instant

/** What an export contains, as text; CSV and PDF both render it. */
class ExportReport(
    val title: String,
    val summary: List<Pair<String, String>>,
    val columns: List<String>,
    val rows: List<ExportRow>,
)

/**
 * One transaction. [cells] follow [ExportColumns]; [signedAmount] is the amount with expenses
 * negative, which the PDF uses for the amount's colour.
 */
class ExportRow(val cells: List<String>, val signedAmount: Double)

/**
 * The table's columns. Tags come last and only when an exported transaction has one, so an export
 * without tags is exactly what it was before tags existed.
 */
object ExportColumns {
    /** Without tags. */
    const val COUNT = 10
    const val CATEGORY = 3
    const val FROM_ACCOUNT = 5
    const val TO_ACCOUNT = 7
    const val AMOUNT = 8
    const val NOTES = 9
    const val TAGS = 10

    /** Text the user typed; the CSV guards it against formulas (see [toCsvSafeText]). */
    val FREE_TEXT: Set<Int> = setOf(CATEGORY, FROM_ACCOUNT, TO_ACCOUNT, NOTES, TAGS)
}

const val EXPORT_TITLE = "Expense Manager"

class ExportReportBuilder(private val text: ExportText) {

    fun build(transactions: List<Transaction>, now: Instant): ExportReport {
        // Double sums in transaction order, as before, so the totals round the same way.
        val totalIncome = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount.amount }
        val totalExpense = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount.amount }

        val summary = listOf(
            text.label(ExportLabel.EXPORTED_ON) to "${text.date(now)} ${text.time(now)}",
            text.label(ExportLabel.TOTAL_TRANSACTIONS) to transactions.size.toString(),
            text.label(ExportLabel.TOTAL_INCOME) to text.amount(totalIncome),
            text.label(ExportLabel.TOTAL_EXPENSE) to text.amount(totalExpense),
            text.label(ExportLabel.NET_BALANCE) to text.amount(totalIncome - totalExpense),
        )
        val hasTags = transactions.any { it.tags.isNotEmpty() }
        val columns = listOfNotNull(
            ExportLabel.DATE,
            ExportLabel.TIME,
            ExportLabel.TRANSACTION_TYPE,
            ExportLabel.CATEGORY,
            ExportLabel.CATEGORY_TYPE,
            ExportLabel.FROM_ACCOUNT,
            ExportLabel.ACCOUNT_TYPE,
            ExportLabel.TO_ACCOUNT,
            ExportLabel.AMOUNT,
            ExportLabel.NOTES,
            ExportLabel.TAGS.takeIf { hasTags },
        ).map(text::label)

        return ExportReport(
            title = EXPORT_TITLE,
            summary = summary,
            columns = columns,
            rows = transactions.map { row(it, hasTags) },
        )
    }

    private fun row(transaction: Transaction, hasTags: Boolean): ExportRow {
        val signedAmount = when (transaction.type) {
            TransactionType.EXPENSE -> -transaction.amount.amount
            else -> transaction.amount.amount
        }
        return ExportRow(
            cells = listOfNotNull(
                text.date(transaction.createdOn),
                text.time(transaction.createdOn),
                text.enumName(transaction.type),
                text.categoryName(transaction.category),
                text.enumName(transaction.category.type),
                transaction.fromAccount.name,
                text.enumName(transaction.fromAccount.type),
                transaction.toAccount?.name ?: "",
                text.amount(signedAmount),
                transaction.notes,
                if (hasTags) transaction.tags.joinToString(", ") { it.name } else null,
            ),
            signedAmount = signedAmount,
        )
    }
}

/** `expense_manager_<epoch millis>.csv|pdf`, as before. */
fun exportFileName(type: ExportFileType, clock: Clock): String {
    val timestamp = clock.now().toEpochMilliseconds()
    return when (type) {
        ExportFileType.CSV -> "expense_manager_$timestamp.csv"
        ExportFileType.PDF -> "expense_manager_$timestamp.pdf"
    }
}
