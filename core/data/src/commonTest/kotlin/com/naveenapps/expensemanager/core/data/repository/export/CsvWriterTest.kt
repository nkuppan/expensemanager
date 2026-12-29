package com.naveenapps.expensemanager.core.data.repository.export

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CsvWriterTest {

    private fun report(vararg rows: List<String>) = ExportReport(
        title = EXPORT_TITLE,
        summary = listOf("Total" to "2", "Say \"hi\"" to "a,b"),
        columns = List(ExportColumns.COUNT) { "c$it" },
        rows = rows.map { ExportRow(it, 0.0) },
    )

    private fun cells(notes: String, category: String = "cat", from: String = "from", to: String = "") = listOf("d", "t", "type", category, "ct", from, "at", to, "1.00", notes)

    @Test
    fun everyFieldIsQuotedAndRowsEndWithNewline() {
        val csv = CsvWriter.encode(report(cells("plain"))).decodeToString()

        assertEquals(
            "\"Total\",\"2\"\n" +
                "\"Say \"\"hi\"\"\",\"a,b\"\n" +
                "\n" +
                "\"c0\",\"c1\",\"c2\",\"c3\",\"c4\",\"c5\",\"c6\",\"c7\",\"c8\",\"c9\"\n" +
                "\"d\",\"t\",\"type\",\"cat\",\"ct\",\"from\",\"at\",\"\",\"1.00\",\"plain\"\n",
            csv,
        )
    }

    @Test
    fun newlinesAndCommasStayInsideTheQuotes() {
        val csv = CsvWriter.encode(report(cells("one, two\nthree\r\nfour"))).decodeToString()

        assertTrue(csv.endsWith(",\"one, two\nthree\r\nfour\"\n"))
    }

    @Test
    fun freeTextColumnsAreGuardedOthersAreNot() {
        val row = listOf("-d", "t", "type", "=cat", "ct", "-2", "at", "@home", "-1.00", "+note")
        val csv = CsvWriter.encode(report(row)).decodeToString()

        assertTrue(csv.endsWith("\"-d\",\"t\",\"type\",\"'=cat\",\"ct\",\"'-2\",\"at\",\"'@home\",\"-1.00\",\"'+note\"\n"))
    }

    @Test
    fun formulaGuardKeepsQuotesDoubled() {
        val csv = CsvWriter.encode(report(cells("=HYPERLINK(\"http://x\")"))).decodeToString()

        assertTrue(csv.endsWith(",\"'=HYPERLINK(\"\"http://x\"\")\"\n"))
    }

    @Test
    fun tagsAreGuardedToo() {
        val csv = CsvWriter.encode(report(cells("note") + "=trip, office")).decodeToString()

        assertTrue(csv.endsWith(",\"note\",\"'=trip, office\"\n"))
    }

    @Test
    fun utf8WithoutBom() {
        val bytes = CsvWriter.encode(report(cells("Café ☕ قهوة")))

        assertEquals('"'.code.toByte(), bytes[0])
        assertTrue(bytes.decodeToString().contains("Café ☕ قهوة"))
    }

    @Test
    fun emptyReportHasSummaryBlankLineAndHeader() {
        val csv = CsvWriter.encode(report()).decodeToString()

        assertEquals(4, csv.count { it == '\n' })
        assertTrue(csv.endsWith("\"c9\"\n"))
    }
}
