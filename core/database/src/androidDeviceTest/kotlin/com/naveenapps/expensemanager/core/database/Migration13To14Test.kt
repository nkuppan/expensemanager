package com.naveenapps.expensemanager.core.database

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

/**
 * Migration 13→14 (OpenSpec change add-transaction-tags): the `tag` and `transaction_tag` tables.
 * New tables only, so every existing row must stay as it was.
 */
@RunWith(AndroidJUnit4::class)
class Migration13To14Test {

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

    @Test
    @Throws(IOException::class)
    fun afterMigration_tagTablesExistEmptyAndMatchSchema() = runBlocking<Unit> {
        helper.createDatabase(13).close()

        // Validates every table, indices included, against 14.json.
        val db = helper.runMigrationsAndValidate(14, listOf(MIGRATION_13_14))

        assertThat(column(db, "SELECT id FROM tag")).isEmpty()
        assertThat(column(db, "SELECT tag_id FROM transaction_tag")).isEmpty()
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun afterMigration_otherTablesAreUntouched() = runBlocking<Unit> {
        helper.createDatabase(13).apply {
            insertSampleData(this)
            close()
        }

        val db = helper.runMigrationsAndValidate(14, listOf(MIGRATION_13_14))

        assertThat(column(db, "SELECT id || '|' || notes || '|' || amount || '|' || created_on FROM `transaction` ORDER BY id"))
            .containsExactly("lunch|Lunch|12.75|5000", "taxi|Taxi|8.5|6000").inOrder()
        assertThat(column(db, "SELECT id || '|' || name FROM category")).containsExactly("food|Food")
        assertThat(column(db, "SELECT id || '|' || amount FROM account")).containsExactly("cash|900.0")
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun afterMigration_deletingATagOrATransactionDeletesOnlyTheLinks() = runBlocking<Unit> {
        helper.createDatabase(13).apply {
            insertSampleData(this)
            close()
        }
        val db = helper.runMigrationsAndValidate(14, listOf(MIGRATION_13_14))
        // SQLite leaves FK enforcement off per connection unless asked; Room turns it on for the
        // app's connections.
        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL("INSERT INTO tag (id, name, created_on, updated_on) VALUES ('trip', 'Trip', 1, 1), ('work', 'Work', 1, 1)")
        db.execSQL(
            "INSERT INTO transaction_tag (transaction_id, tag_id) " +
                "VALUES ('lunch', 'trip'), ('lunch', 'work'), ('taxi', 'trip'), ('taxi', 'work')",
        )

        db.execSQL("DELETE FROM tag WHERE id = 'trip'")
        assertThat(column(db, "SELECT transaction_id || '|' || tag_id FROM transaction_tag ORDER BY transaction_id"))
            .containsExactly("lunch|work", "taxi|work").inOrder()
        assertThat(column(db, "SELECT id FROM `transaction` ORDER BY id")).containsExactly("lunch", "taxi").inOrder()

        db.execSQL("DELETE FROM `transaction` WHERE id = 'taxi'")
        assertThat(column(db, "SELECT transaction_id FROM transaction_tag")).containsExactly("lunch")
        assertThat(column(db, "SELECT id FROM tag")).containsExactly("work")
        db.close()
    }

    private fun insertSampleData(db: SQLiteConnection) {
        db.execSQL(
            """
            INSERT INTO category (id, name, type, icon_background_color, icon_name, updated_on, created_on)
            VALUES ('food', 'Food', 1, '#F44336', 'restaurant', 1000, 1000)
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO account
                (id, name, type, icon_background_color, icon_name, amount, credit_limit, sequence, created_on, updated_on)
            VALUES ('cash', 'Cash', 0, '#43A546', 'payments', 900.0, 0.0, 0, 1000, 1000)
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO `transaction`
                (id, notes, category_id, from_account_id, type, amount, image_path, created_on, updated_on, to_account_id)
            VALUES ('lunch', 'Lunch', 'food', 'cash', 1, 12.75, '', 5000, 5000, NULL),
                   ('taxi', 'Taxi', 'food', 'cash', 1, 8.5, '', 6000, 6000, NULL)
            """.trimIndent(),
        )
    }

    private fun column(db: SQLiteConnection, sql: String): List<String> = db.query(sql).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(cursor.getString(0))
        }
    }
}
