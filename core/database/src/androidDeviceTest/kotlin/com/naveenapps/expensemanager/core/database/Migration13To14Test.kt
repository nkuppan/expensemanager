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

private const val TEST_DB = "migration_13_to_14_test"

/**
 * Migration 13→14 adds only the ai_cache table. A new table cannot change existing rows, so the
 * test pins the schema (including Room's index) and checks that a pre-existing category survives.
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

    @Before
    fun deleteTestDatabase() {
        InstrumentationRegistry.getInstrumentation().targetContext.deleteDatabase(TEST_DB)
    }

    @Test
    @Throws(IOException::class)
    fun afterMigration_aiCacheTableAndIndexMatchSchema() = runBlocking<Unit> {
        helper.createDatabase(13).close()

        // Validates every table, indices included, against 14.json.
        val db = helper.runMigrationsAndValidate(14, listOf(MIGRATION_13_14))

        assertThat(columnNames(db, "ai_cache")).containsExactly(
            "key",
            "payload",
            "locale",
            "created_on",
            "expires_on",
            "schema_version",
        ).inOrder()
        assertThat(indexNames(db, "ai_cache")).containsExactly("index_ai_cache_expires_on")

        db.execSQL(
            "INSERT INTO ai_cache (`key`, payload, locale, created_on, expires_on, schema_version) " +
                "VALUES ('c:1', '{}', 'en', 1000, 2000, 1)",
        )
        assertThat(column(db, "SELECT `key` FROM ai_cache")).containsExactly("c:1")
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun afterMigration_existingRowsAreUntouched() = runBlocking<Unit> {
        val db13 = helper.createDatabase(13)
        db13.execSQL(
            "INSERT INTO category (id, name, type, icon_background_color, icon_name, updated_on, created_on) " +
                "VALUES ('food', 'Food', 0, '#43A546', 'restaurant', 1000, 1000)",
        )
        db13.close()

        val db = helper.runMigrationsAndValidate(14, listOf(MIGRATION_13_14))
        assertThat(column(db, "SELECT id FROM category")).containsExactly("food")
        assertThat(column(db, "SELECT name FROM category")).containsExactly("Food")
        db.close()
    }

    private fun column(db: SQLiteConnection, sql: String): List<String> = db.query(sql).use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.getString(0)) }
    }

    private fun columnNames(db: SQLiteConnection, table: String): List<String> = db.query("PRAGMA table_info(`$table`)").use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
        }
    }

    private fun indexNames(db: SQLiteConnection, table: String): List<String> = db.query("PRAGMA index_list(`$table`)").use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                if (!name.startsWith("sqlite_autoindex")) add(name)
            }
        }
    }
}
