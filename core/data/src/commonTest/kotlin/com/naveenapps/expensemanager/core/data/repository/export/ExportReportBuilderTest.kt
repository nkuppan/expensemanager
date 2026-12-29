package com.naveenapps.expensemanager.core.data.repository.export

import com.naveenapps.expensemanager.core.data.repository.export.ExportTestData.NOW
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Tag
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
    fun tagsAreTheLastColumnOnlyWhenATransactionHasSome() {
        val food = ExportTestData.category("Food", CategoryType.EXPENSE)
        val bank = ExportTestData.account("Bank")
        val plain = ExportTestData.transaction(TransactionType.EXPENSE, 1.0, food, bank, notes = "plain")
        val tagged = plain.copy(tags = listOf(Tag("1", "Goa trip", NOW, NOW), Tag("2", "Office", NOW, NOW)))

        val without = builder.build(listOf(plain), NOW)
        assertEquals(ExportColumns.COUNT, without.columns.size)
        assertEquals(ExportColumns.COUNT, without.rows.single().cells.size)

        val with = builder.build(listOf(plain, tagged), NOW)
        assertEquals("TAGS", with.columns[ExportColumns.TAGS])
        assertEquals(listOf("", "Goa trip, Office"), with.rows.map { it.cells[ExportColumns.TAGS] })
        assertEquals("plain", with.rows[1].cells[ExportColumns.NOTES])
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

    @Test
    fun fileNameUsesTheClock() {
        assertEquals("expense_manager_${NOW.toEpochMilliseconds()}.csv", exportFileName(ExportFileType.CSV, ExportTestData.fixedClock))
        assertEquals("expense_manager_${NOW.toEpochMilliseconds()}.pdf", exportFileName(ExportFileType.PDF, ExportTestData.fixedClock))
    }
}
