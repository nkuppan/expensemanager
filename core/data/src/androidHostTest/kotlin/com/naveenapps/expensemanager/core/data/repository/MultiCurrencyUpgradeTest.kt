package com.naveenapps.expensemanager.core.data.repository

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.database.DATABASE_NAME
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.LegacyCurrencyCodeProvider
import com.naveenapps.expensemanager.core.database.di.DatabaseModule
import com.naveenapps.expensemanager.core.database.di.open
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/**
 * A version-13 database file (the last one before multi-currency, written from its exported
 * schema) opened by the app's own database module: Room runs 13→14 on real SQLite and validates
 * the result. The device test `Migration13To14Test` covers the same step on a phone.
 */
@RunWith(AndroidJUnit4::class)
class MultiCurrencyUpgradeTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun writeVersion13Database() {
        val schema = Json.parseToJsonElement(File(SCHEMA_13).readText()).jsonObject.getValue("database").jsonObject
        val file = context.getDatabasePath(DATABASE_NAME).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            schema.getValue("entities").jsonArray.map { it.jsonObject }.forEach { entity ->
                val table = entity.getValue("tableName").jsonPrimitive.content
                val indices = entity["indices"]?.jsonArray.orEmpty().map { it.jsonObject }
                (listOf(entity) + indices).forEach {
                    db.execSQL(it.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
                }
            }
            schema.getValue("setupQueries").jsonArray.forEach { db.execSQL(it.jsonPrimitive.content) }
            db.execSQL(
                "INSERT INTO category (id, name, type, icon_background_color, icon_name, updated_on, created_on) " +
                    "VALUES ('c1', 'Food', 1, '#FFFFFF', 'restaurant', 0, 0)",
            )
            db.execSQL(
                "INSERT INTO account (id, name, type, icon_background_color, icon_name, amount, credit_limit, sequence, created_on, updated_on) " +
                    "VALUES ('a1', 'Cash', 0, '#FFFFFF', 'savings', 50.0, 0.0, 0, 0, 0), ('a2', 'Bank', 0, '#FFFFFF', 'savings', 100.0, 0.0, 1, 0, 0)",
            )
            db.execSQL(
                "INSERT INTO `transaction` (id, notes, category_id, from_account_id, type, amount, image_path, created_on, updated_on, to_account_id) " +
                    "VALUES ('t1', '', 'c1', 'a1', 1, 10.0, '', 0, 0, NULL), ('t2', '', 'c1', 'a1', 2, 20.0, '', 0, 0, 'a2')",
            )
            db.execSQL("INSERT INTO transaction_attachment (id, transaction_id, image_path, created_on) VALUES ('att1', 't1', '/receipt.jpg', 0)")
            db.version = 13
        }
    }

    @Test
    fun aVersion13FileUpgradesWithEveryRowInTheLegacyCurrency() = runBlocking<Unit> {
        writeVersion13Database()
        val app = koinApplication {
            androidContext(context)
            modules(DatabaseModule, module { single<LegacyCurrencyCodeProvider> { LegacyCurrencyCodeProvider { "SYP" } } })
        }
        val database = app.koin.get<ExpenseManagerDatabase>()
        try {
            database.open()

            val accounts = database.accountDao().getAccounts().first()
            assertThat(accounts.map { it.id to it.amount }).containsExactly("a1" to 50.0, "a2" to 100.0)
            assertThat(accounts.map { it.currencyCode }.toSet()).containsExactly("SYP")
            assertThat(accounts.none { it.isArchived }).isTrue()

            val transactions = listOf("t1", "t2").map { checkNotNull(database.transactionDao().findEntityById(it)) }
            assertThat(transactions.flatMap { listOf(it.fromCurrencyCode, it.toCurrencyCode) }.toSet()).containsExactly("SYP")
            assertThat(transactions.all { it.rateSnapshotId == null }).isTrue()
            assertThat(database.transactionDao().getTransactionAttachments("t1").map { it.id }).containsExactly("att1")
        } finally {
            database.close()
            app.close()
        }
    }

    private companion object {
        const val SCHEMA_13 = "../database/schemas/com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase/13.json"
    }
}
