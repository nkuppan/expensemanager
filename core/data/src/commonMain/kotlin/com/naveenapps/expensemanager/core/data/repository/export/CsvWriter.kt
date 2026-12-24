package com.naveenapps.expensemanager.core.data.repository.export

/**
 * Writes a report as CSV, byte for byte what opencsv's `CSVWriter` wrote with its defaults
 * (pinned by CsvLegacyEquivalenceTest): every field quoted, `"` doubled, `,` between fields, `\n`
 * after every row (the empty row between summary and table is just `\n`), UTF-8 without a BOM.
 */
object CsvWriter {

    fun encode(report: ExportReport): ByteArray {
        val out = StringBuilder()
        report.summary.forEach { (label, value) -> out.appendRow(listOf(label, value)) }
        out.appendRow(emptyList())
        out.appendRow(report.columns.withCurrencyCells(report.currencyColumns))
        report.rows.forEach { row ->
            out.appendRow(
                row.cells.mapIndexed { index, cell ->
                    if (index in ExportColumns.FREE_TEXT) cell.toCsvSafeText() else cell
                }.withCurrencyCells(row.currencyCells),
            )
        }
        return out.toString().encodeToByteArray()
    }

    /** The currency cells go right after the amount, before the notes. */
    private fun List<String>.withCurrencyCells(cells: List<String>): List<String> = take(ExportColumns.AMOUNT + 1) + cells + drop(ExportColumns.AMOUNT + 1)

    private fun StringBuilder.appendRow(fields: List<String>) {
        fields.forEachIndexed { index, field ->
            if (index > 0) append(SEPARATOR)
            append(QUOTE)
            append(field.replace(QUOTE, "$QUOTE$QUOTE"))
            append(QUOTE)
        }
        append(LINE_END)
    }

    private const val SEPARATOR = ','
    private const val QUOTE = "\""
    private const val LINE_END = '\n'
}

/**
 * Spreadsheet apps run a cell starting with = + - @ (or a tab/CR) as a formula, so free text
 * such as notes or names could execute when the CSV is opened. Prefixing a quote keeps it text.
 */
internal fun String.toCsvSafeText(): String = if (isNotEmpty() && first() in CSV_FORMULA_PREFIXES) "'$this" else this

private val CSV_FORMULA_PREFIXES = setOf('=', '+', '-', '@', '\t', '\r')
