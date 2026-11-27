package com.naveenapps.expensemanager.core.database

import android.database.sqlite.SQLiteDatabase
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TEST_DB = "migration_test"

private val LINK_TABLES = listOf("budget_category_relation", "budget_account_relation")

/**
 * Migration 12→13 (OpenSpec change add-budget-relation-indexes): indexes for the foreign-key
 * columns of the budget link tables. Index-only, so every row must stay as it was.
 */
@RunWith(AndroidJUnit4::class)
class Migration12To13Test {

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = InstrumentationRegistry.getInstrumentation(),
        file = InstrumentationRegistry.getInstrumentation().targetContext.getDatabasePath(TEST_DB),
        driver = AndroidSQLiteDriver(),
        databaseClass = ExpenseManagerDatabase::class,
    )

    // The driver-based helper reuses one file and opens whatever is there. Start every test from
    // no database.
    @Before
    fun deleteTestDatabase() {
        InstrumentationRegistry.getInstrumentation().targetContext.deleteDatabase(TEST_DB)
    }

    // region schema

    @Test
    @Throws(IOException::class)
    fun afterMigration_linkIndicesExistAndMatchSchema() = runBlocking<Unit> {
        helper.createDatabase(12).close()

        // Validates every table, indices included, against 13.json.
        val db = helper.runMigrationsAndValidate(13, listOf(MIGRATION_12_13))

        assertThat(indexNames(db, "budget_category_relation")).containsExactly(
            "index_budget_category_relation_budget_id",
            "index_budget_category_relation_category_id",
        )
        assertThat(indexNames(db, "budget_account_relation")).containsExactly(
            "index_budget_account_relation_budget_id",
            "index_budget_account_relation_account_id",
        )
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun afterMigration_linkQueriesUseTheNewIndices() = runBlocking<Unit> {
        helper.createDatabase(12).close()
        val db = helper.runMigrationsAndValidate(13, listOf(MIGRATION_12_13))

        assertThat(queryPlan("SELECT * FROM budget_category_relation WHERE budget_id = 'b1'"))
            .contains("index_budget_category_relation_budget_id")
        assertThat(queryPlan("SELECT * FROM budget_category_relation WHERE category_id = 'food'"))
            .contains("index_budget_category_relation_category_id")
        assertThat(queryPlan("SELECT * FROM budget_account_relation WHERE budget_id = 'b1'"))
            .contains("index_budget_account_relation_budget_id")
        assertThat(queryPlan("SELECT * FROM budget_account_relation WHERE account_id = 'cash'"))
            .contains("index_budget_account_relation_account_id")
        db.close()
    }

    // endregion

    // region data

    @Test
    @Throws(IOException::class)
    fun afterMigration_linkRowsAndOtherTablesAreUnchanged() = runBlocking<Unit> {
        val db12 = helper.createDatabase(12)
        insertSampleData(db12)
        val before = TABLES.associateWith { rows(db12, it) }
        val otherIndexesBefore = (TABLES - LINK_TABLES.toSet()).associateWith { indexNames(db12, it) }
        db12.close()

        val db = helper.runMigrationsAndValidate(13, listOf(MIGRATION_12_13))

        TABLES.forEach { table -> assertThat(rows(db, table)).isEqualTo(before.getValue(table)) }
        assertThat(rows(db, "budget_category_relation")).hasSize(3)
        assertThat(rows(db, "budget_account_relation")).hasSize(2)
        (TABLES - LINK_TABLES.toSet()).forEach { table ->
            assertThat(indexNames(db, table)).isEqualTo(otherIndexesBefore.getValue(table))
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun afterMigration_deletingABudgetCategoryOrAccountStillCascades() = runBlocking<Unit> {
        helper.createDatabase(12).apply {
            insertSampleData(this)
            close()
        }
        val db = helper.runMigrationsAndValidate(13, listOf(MIGRATION_12_13))
        // SQLite leaves FK enforcement off per connection unless asked; Room turns it on for
        // the app's connections, so turn it on here to test the cascades the app relies on.
        db.execSQL("PRAGMA foreign_keys = ON")

        db.execSQL("DELETE FROM category WHERE id = 'food'")
        assertThat(column(db, "SELECT id FROM budget_category_relation ORDER BY id")).containsExactly("bc2", "bc3").inOrder()

        db.execSQL("DELETE FROM account WHERE id = 'cash'")
        assertThat(column(db, "SELECT id FROM budget_account_relation ORDER BY id")).containsExactly("ba2")

        db.execSQL("DELETE FROM budget WHERE id = 'b1'")
        assertThat(column(db, "SELECT id FROM budget_category_relation ORDER BY id")).containsExactly("bc3")
        assertThat(column(db, "SELECT id FROM budget_account_relation ORDER BY id")).isEmpty()
        db.close()
    }

    // endregion

    // region helpers

    /** Two budgets, limited to some categories and accounts: bc1 b1-food, bc2 b1-rent, bc3 b2-rent, ba1 b1-cash, ba2 b1-bank. */
    private fun insertSampleData(db: SQLiteConnection) {
        db.execSQL(
            """
            INSERT INTO category (id, name, type, icon_background_color, icon_name, updated_on, created_on)
            VALUES ('food', 'Food', 1, '#F44336', 'restaurant', 1000, 1000),
                   ('rent', 'Rent', 1, '#3F51B5', 'home', 1000, 1000)
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO account
                (id, name, type, icon_background_color, icon_name, amount, credit_limit, sequence, created_on, updated_on)
            VALUES ('cash', 'Cash', 0, '#43A546', 'payments', 900.0, 0.0, 0, 1000, 1000),
                   ('bank', 'Bank', 0, '#2196F3', 'account_balance', 5000.0, 0.0, 1, 1000, 1000)
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO budget
                (id, selected_month, name, amount, period_type, all_accounts_selected, all_categories_selected, created_on, updated_on)
            VALUES ('b1', '11/2026', 'Monthly', 1500.0, 0, 0, 0, 2000, 2000),
                   ('b2', '11/2026', NULL, 800.0, 0, 1, 0, 2000, 2000)
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO budget_category_relation (id, budget_id, category_id, created_on, updated_on)
            VALUES ('bc1', 'b1', 'food', 3000, 3000), ('bc2', 'b1', 'rent', 3001, 3001), ('bc3', 'b2', 'rent', 3002, 3002)
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO budget_account_relation (id, budget_id, account_id, created_on, updated_on)
            VALUES ('ba1', 'b1', 'cash', 3000, 3000), ('ba2', 'b1', 'bank', 3001, 3001)
            """.trimIndent(),
        )
    }

    /** Every row of [table] as text, in id order, so before/after can be compared exactly. */
    private fun rows(db: SQLiteConnection, table: String): List<String> = db.query("SELECT * FROM `$table` ORDER BY id").use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val values = COLUMNS.getValue(table).map { name ->
                    val index = cursor.getColumnIndexOrThrow(name)
                    if (cursor.isNull(index)) "NULL" else cursor.getString(index)
                }
                add(values.joinToString("|"))
            }
        }
    }

    private fun column(db: SQLiteConnection, sql: String): List<String> = db.query(sql).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(cursor.getString(0))
        }
    }

    private fun indexNames(db: SQLiteConnection, table: String): List<String> = db.query("PRAGMA index_list(`$table`)").use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                // Skip SQLite's own primary-key index.
                if (!name.startsWith("sqlite_autoindex")) add(name)
            }
        }.sorted()
    }

    /**
     * The query plan for [sql] in the migrated database. AndroidSQLiteDriver only treats SELECT,
     * PRAGMA and WITH as row-returning, so `EXPLAIN` is read through Android's own SQLiteDatabase
     * on the same file (the migration is already committed).
     */
    private fun queryPlan(sql: String): String {
        val path = InstrumentationRegistry.getInstrumentation().targetContext.getDatabasePath(TEST_DB).path
        return SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY).use { raw ->
            raw.rawQuery("EXPLAIN QUERY PLAN $sql", null).use { cursor ->
                buildString {
                    while (cursor.moveToNext()) append(cursor.getString(cursor.getColumnIndexOrThrow("detail")))
                }
            }
        }
    }

    private companion object {
        val COLUMNS = mapOf(
            "category" to listOf("id", "name", "type", "icon_background_color", "icon_name", "updated_on", "created_on", "default_category_key", "custom_image_path"),
            "account" to listOf("id", "name", "type", "icon_background_color", "icon_name", "amount", "credit_limit", "sequence", "created_on", "updated_on", "custom_image_path"),
            "budget" to listOf("id", "selected_month", "name", "amount", "period_type", "all_accounts_selected", "all_categories_selected", "created_on", "updated_on"),
            "budget_category_relation" to listOf("id", "budget_id", "category_id", "created_on", "updated_on"),
            "budget_account_relation" to listOf("id", "budget_id", "account_id", "created_on", "updated_on"),
        )
        val TABLES = COLUMNS.keys.toList()
    }

    // endregion
}
