package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.data.repository.export.ExportTestData.NOW
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExportReportBuilderTest {

    private val builder = ExportReportBuilder(FakeExportText())

    @Test
    fun summaryColumnsAndSignedAmounts() {
        val food = ExportTestData.category("Food", CategoryType.EXPENSE, defaultKey = "food")
        val salary = ExportTestData.category("Salary", CategoryType.INCOME)
        val bank = ExportTestData.account("Bank")
        val card = ExportTestData.account("Card", AccountType.CREDIT)
        val transactions = listOf(
            ExportTestData.transaction(TransactionType.INCOME, 100.0, salary, bank, notes = "pay"),
            ExportTestData.transaction(TransactionType.EXPENSE, 30.25, food, card, notes = "lunch"),
            ExportTestData.transaction(TransactionType.TRANSFER, 50.0, salary, bank, to = card),
        )

        val report = builder.build(transactions, NOW)

        assertEquals(EXPORT_TITLE, report.title)
        assertEquals(
            listOf(
                "EXPORTED_ON" to "2026-03-14 09:26",
                "TOTAL_TRANSACTIONS" to "3",
                "TOTAL_INCOME" to "100.00",
                "TOTAL_EXPENSE" to "30.25",
                "NET_BALANCE" to "69.75",
            ),
            report.summary,
        )
        assertEquals(
            listOf(
                "DATE",
                "TIME",
                "TRANSACTION_TYPE",
                "CATEGORY",
                "CATEGORY_TYPE",
                "FROM_ACCOUNT",
                "ACCOUNT_TYPE",
                "TO_ACCOUNT",
                "AMOUNT",
                "NOTES",
            ),
            report.columns,
        )
        assertEquals(
            listOf("2026-03-14", "09:26", "expense", "[food]", "expense", "Card", "credit", "", "-30.25", "lunch"),
            report.rows[1].cells,
        )
        assertEquals(-30.25, report.rows[1].signedAmount)
        assertEquals(100.0, report.rows[0].signedAmount)
        assertEquals("Card", report.rows[2].cells[ExportColumns.TO_ACCOUNT])
        assertEquals(50.0, report.rows[2].signedAmount)
        assertTrue(report.rows.all { it.cells.size == ExportColumns.COUNT })
    }

    @Test
    fun emptyExportHasSummaryAndHeadersOnly() {
        val report = builder.build(emptyList(), NOW)

        assertEquals("0", report.summary[1].second)
        assertEquals("0.00", report.summary[2].second)
        assertEquals("0.00", report.summary[4].second)
        assertEquals(ExportColumns.COUNT, report.columns.size)
        assertTrue(report.rows.isEmpty())
    }

    private fun severalCurrencies() = ExportTestData.category("Salary", CategoryType.INCOME).let { salary ->
        val dollars = ExportTestData.account("Bank", currencyCode = "USD")
        val euros = ExportTestData.account("Euros", currencyCode = "EUR")
        listOf(
            ExportTestData.transaction(TransactionType.INCOME, 100.0, salary, dollars, notes = "pay"),
            ExportTestData.transaction(TransactionType.EXPENSE, 30.0, salary, euros, notes = "=food"),
            ExportTestData.transaction(TransactionType.TRANSFER, 50.0, salary, dollars, to = euros, rate = 0.5),
        )
    }

    @Test
    fun severalCurrenciesAreNeverAddedUp() {
        val report = builder.build(severalCurrencies(), NOW)

        assertEquals(
            listOf(
                "TOTAL_INCOME (EUR)" to "0.00",
                "TOTAL_EXPENSE (EUR)" to "30.00",
                "NET_BALANCE (EUR)" to "-30.00",
                "TOTAL_INCOME (USD)" to "100.00",
                "TOTAL_EXPENSE (USD)" to "0.00",
                "NET_BALANCE (USD)" to "100.00",
            ),
            report.summary.drop(2),
        )
        assertEquals(listOf("CURRENCY", "RECEIVED_AMOUNT", "RECEIVED_CURRENCY", "EXCHANGE_RATE"), report.currencyColumns)
        assertEquals(listOf("USD", "", "", ""), report.rows[0].currencyCells)
        assertEquals(listOf("USD", "25.00", "EUR", "0.5"), report.rows[2].currencyCells)
        assertEquals("-30.00 EUR", report.rows[1].amountWithCurrency)
        assertEquals("50.00 USD → 25.00 EUR", report.rows[2].amountWithCurrency)
    }

    @Test
    fun csvPutsTheCurrencyCellsAfterTheAmountAndStillGuardsNotes() {
        val lines = CsvWriter.encode(builder.build(severalCurrencies(), NOW)).decodeToString().lines()

        assertTrue(lines.any { it.endsWith("\"AMOUNT\",\"CURRENCY\",\"RECEIVED_AMOUNT\",\"RECEIVED_CURRENCY\",\"EXCHANGE_RATE\",\"NOTES\"") })
        assertTrue(lines.any { it.endsWith("\"-30.00\",\"EUR\",\"\",\"\",\"\",\"'=food\"") })
    }

    @Test
    fun oneCurrencyLooksAsBefore() {
        val report = builder.build(ExportTestData.many(3), NOW)

        assertTrue(report.currencyColumns.isEmpty())
        assertTrue(report.rows.all { it.currencyCells.isEmpty() && it.amountWithCurrency == it.cells[ExportColumns.AMOUNT] })
    }

    @Test
    fun fileNameUsesTheClock() {
        assertEquals("expense_manager_${NOW.toEpochMilliseconds()}.csv", exportFileName(ExportFileType.CSV, ExportTestData.fixedClock))
        assertEquals("expense_manager_${NOW.toEpochMilliseconds()}.pdf", exportFileName(ExportFileType.PDF, ExportTestData.fixedClock))
    }
}
