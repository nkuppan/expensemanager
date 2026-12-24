package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * What an export contains, as text; CSV and PDF both render it. [currencyColumns] is empty while
 * everything is in one currency; otherwise it heads each row's [ExportRow.currencyCells].
 */
class ExportReport(
    val title: String,
    val summary: List<Pair<String, String>>,
    val columns: List<String>,
    val rows: List<ExportRow>,
    val currencyColumns: List<String> = emptyList(),
)

/**
 * One transaction. [cells] follow [ExportColumns]; [signedAmount] is the amount with expenses
 * negative, which the PDF uses for the amount's colour. When more than one currency is involved,
 * [currencyCells] are the CSV's extra cells after the amount, and [amountWithCurrency] is the
 * PDF's amount, e.g. `-100.00 USD → 92.00 EUR`.
 */
class ExportRow(
    val cells: List<String>,
    val signedAmount: Double,
    val currencyCells: List<String> = emptyList(),
    val amountWithCurrency: String = cells[ExportColumns.AMOUNT],
)

object ExportColumns {
    const val COUNT = 10
    const val CATEGORY = 3
    const val FROM_ACCOUNT = 5
    const val TO_ACCOUNT = 7
    const val AMOUNT = 8
    const val NOTES = 9

    /** Text the user typed; the CSV guards it against formulas (see [toCsvSafeText]). */
    val FREE_TEXT: Set<Int> = setOf(CATEGORY, FROM_ACCOUNT, TO_ACCOUNT, NOTES)
}

const val EXPORT_TITLE = "Expense Manager"

class ExportReportBuilder(private val text: ExportText) {

    fun build(transactions: List<Transaction>, now: Instant): ExportReport {
        val multiCurrency = transactions.involveSeveralCurrencies()

        val summary = listOf(
            text.label(ExportLabel.EXPORTED_ON) to "${text.date(now)} ${text.time(now)}",
            text.label(ExportLabel.TOTAL_TRANSACTIONS) to transactions.size.toString(),
        ) + totals(transactions, multiCurrency)
        val columns = listOf(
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
        ).map(text::label)

        return ExportReport(
            title = EXPORT_TITLE,
            summary = summary,
            columns = columns,
            rows = transactions.map { row(it, multiCurrency) },
            currencyColumns = if (multiCurrency) {
                listOf(
                    ExportLabel.CURRENCY,
                    ExportLabel.RECEIVED_AMOUNT,
                    ExportLabel.RECEIVED_CURRENCY,
                    ExportLabel.EXCHANGE_RATE,
                ).map(text::label)
            } else {
                emptyList()
            },
        )
    }

    /** Income, expense and net: once without a code for one currency, else per currency, never added up. */
    private fun totals(transactions: List<Transaction>, multiCurrency: Boolean): List<Pair<String, String>> {
        val totals = transactions.totalsByCurrency().ifEmpty { listOf(CurrencyTotals("", income = 0.0, expense = 0.0)) }
        return totals.flatMap { total ->
            val suffix = if (multiCurrency) " (${total.currencyCode})" else ""
            listOf(
                text.label(ExportLabel.TOTAL_INCOME) + suffix to text.amount(total.income),
                text.label(ExportLabel.TOTAL_EXPENSE) + suffix to text.amount(total.expense),
                text.label(ExportLabel.NET_BALANCE) + suffix to text.amount(total.net),
            )
        }
    }

    private fun row(transaction: Transaction, multiCurrency: Boolean): ExportRow {
        val signedAmount = when (transaction.type) {
            TransactionType.EXPENSE -> -transaction.amount.amount
            else -> transaction.amount.amount
        }
        val amount = text.amount(signedAmount)
        val received = transaction.receivedAmount()?.let(text::amount)
        return ExportRow(
            cells = listOf(
                text.date(transaction.createdOn),
                text.time(transaction.createdOn),
                text.enumName(transaction.type),
                text.categoryName(transaction.category),
                text.enumName(transaction.category.type),
                transaction.fromAccount.name,
                text.enumName(transaction.fromAccount.type),
                transaction.toAccount?.name ?: "",
                amount,
                transaction.notes,
            ),
            signedAmount = signedAmount,
            currencyCells = if (multiCurrency) {
                listOf(
                    transaction.fromCurrencyCode,
                    received.orEmpty(),
                    if (received != null) transaction.toCurrencyCode else "",
                    transaction.rateSnapshot?.rate?.toString().orEmpty(),
                )
            } else {
                emptyList()
            },
            amountWithCurrency = when {
                !multiCurrency -> amount
                received == null -> "$amount ${transaction.fromCurrencyCode}"
                else -> "$amount ${transaction.fromCurrencyCode} → $received ${transaction.toCurrencyCode}"
            },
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
