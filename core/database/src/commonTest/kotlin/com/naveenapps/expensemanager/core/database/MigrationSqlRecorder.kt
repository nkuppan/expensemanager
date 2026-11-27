package com.naveenapps.expensemanager.core.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement

/**
 * Records the SQL a migration runs on a [SQLiteConnection], without a real database (OpenSpec
 * changes move-database-to-sqlite-driver, design D2, and make-core-database-multiplatform, design
 * D7). Plain Kotlin, so it runs on the JVM and on the iOS simulator. Only the calls the migrations
 * make are supported; anything else fails, so a new kind of call can't slip by unrecorded.
 *
 * The output format and the canned answers are the ones the golden file was recorded with:
 * - a statement run through `execSQL` or `prepare`+`step` is recorded as its SQL, followed by a
 *   [bindingsLine] when values were bound (migration 4→5);
 * - a read (`SELECT …`, `PRAGMA table_info`) is recorded as `QUERY: <sql>` when prepared. The
 *   count is answered 1 (so the fallback-account path runs) and `PRAGMA table_info` lists
 *   [CANNED_COLUMNS], as a v1 table that has them all.
 */
class MigrationSqlRecorder {

    val statements = mutableListOf<String>()

    val connection: SQLiteConnection = object : SQLiteConnection {
        override fun prepare(sql: String): SQLiteStatement = statement(sql)

        override fun close() = Unit

        override fun toString() = "Recording SQLiteConnection"
    }

    private fun statement(sql: String): SQLiteStatement = when {
        sql.startsWith("PRAGMA table_info") -> ColumnsStatement(sql)
        sql.startsWith("SELECT") -> CountStatement(sql)
        else -> WriteStatement(sql)
    }

    private inner class WriteStatement(private val sql: String) : UnsupportedStatement("a write") {
        private val bindings = mutableMapOf<Int, Any?>()
        private var stepped = false

        override fun bindText(index: Int, value: String) = bind(index, value)

        override fun bindLong(index: Int, value: Long) = bind(index, value)

        override fun bindDouble(index: Int, value: Double) = bind(index, value)

        override fun bindBlob(index: Int, value: ByteArray) = bind(index, value)

        override fun bindNull(index: Int) = bind(index, null)

        private fun bind(index: Int, value: Any?) {
            bindings[index] = value
        }

        override fun step(): Boolean {
            check(!stepped) { "A write statement is stepped once" }
            stepped = true
            val values = bindings.entries.sortedBy { it.key }.map { it.value }
            statements += if (values.isEmpty()) sql else sql + bindingsLine(values)
            return false
        }
    }

    private inner class CountStatement(sql: String) : UnsupportedStatement("a count") {
        private var stepped = false

        init {
            statements += "QUERY: $sql"
        }

        override fun step(): Boolean = (!stepped).also { stepped = true }

        override fun getLong(index: Int): Long = 1L.also { require(index == 0) }
    }

    private inner class ColumnsStatement(sql: String) : UnsupportedStatement("PRAGMA table_info") {
        private var position = -1

        init {
            statements += "QUERY: $sql"
        }

        override fun getColumnCount(): Int = TABLE_INFO_COLUMNS.size

        override fun getColumnName(index: Int): String = TABLE_INFO_COLUMNS[index]

        override fun step(): Boolean = ++position < CANNED_COLUMNS.size

        override fun getText(index: Int): String = CANNED_COLUMNS[position].also { require(TABLE_INFO_COLUMNS[index] == "name") }
    }

    /** Fails on every call a recorded statement doesn't expect. */
    private abstract class UnsupportedStatement(private val kind: String) : SQLiteStatement {
        private fun unexpected(name: String): Nothing = error("Unexpected SQLiteStatement.$name on $kind")

        override fun bindBlob(index: Int, value: ByteArray): Unit = unexpected("bindBlob")

        override fun bindDouble(index: Int, value: Double): Unit = unexpected("bindDouble")

        override fun bindLong(index: Int, value: Long): Unit = unexpected("bindLong")

        override fun bindText(index: Int, value: String): Unit = unexpected("bindText")

        override fun bindNull(index: Int): Unit = unexpected("bindNull")

        override fun getBlob(index: Int): ByteArray = unexpected("getBlob")

        override fun getDouble(index: Int): Double = unexpected("getDouble")

        override fun getLong(index: Int): Long = unexpected("getLong")

        override fun getText(index: Int): String = unexpected("getText")

        override fun isNull(index: Int): Boolean = unexpected("isNull")

        override fun getColumnCount(): Int = unexpected("getColumnCount")

        override fun getColumnName(index: Int): String = unexpected("getColumnName")

        override fun getColumnType(index: Int): Int = unexpected("getColumnType")

        override fun step(): Boolean = unexpected("step")

        override fun reset(): Unit = unexpected("reset")

        override fun clearBindings(): Unit = unexpected("clearBindings")

        override fun close() = Unit

        override fun toString() = "Recording SQLiteStatement ($kind)"
    }

    companion object {
        /** The result columns of `PRAGMA table_info`, as SQLite reports them. */
        private val TABLE_INFO_COLUMNS = listOf("cid", "name", "type", "notnull", "dflt_value", "pk")

        /** How bound values are recorded after a statement's SQL (the golden file's format). */
        fun bindingsLine(values: List<Any?>): String = "\nBIND: " + values.joinToString(", ") { "$it" }

        /** The old-table columns every `PRAGMA table_info` reports: current names and the older ones the migration maps. */
        val CANNED_COLUMNS = listOf(
            "id", "name", "type", "amount", "notes", "created_on", "updated_on",
            "background_color", "category_type", "account_id", "icon_name",
        )
    }
}
