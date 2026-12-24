package com.naveenapps.expensemanager.core.database

import androidx.room3.useReaderConnection
import com.naveenapps.expensemanager.core.database.entity.AccountEntity
import com.naveenapps.expensemanager.core.database.entity.CategoryEntity
import com.naveenapps.expensemanager.core.database.entity.TransactionEntity
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory

/**
 * A real database file on the iOS simulator, through the same entities, DAOs and configuration as
 * Android (OpenSpec change make-core-database-multiplatform, task 3.2, spec "iOS database file").
 */
@OptIn(ExperimentalForeignApi::class)
class DatabaseRoundTripTest {

    private val directory = NSTemporaryDirectory().trimEnd('/') + "/database-" + Uuid.random().toString()

    private val created = Instant.fromEpochMilliseconds(1_764_000_000_123)
    private val updated = Instant.fromEpochMilliseconds(1_764_086_400_456)

    private val account = AccountEntity(
        id = "account-1",
        name = "Wallet",
        type = AccountType.REGULAR,
        iconBackgroundColor = "#43A546",
        iconName = "account_balance_wallet",
        amount = 1250.5,
        creditLimit = 0.0,
        sequence = 1,
        createdOn = created,
        updatedOn = updated,
        currencyCode = "USD",
    )
    private val category = CategoryEntity(
        id = "category-1",
        name = "Food",
        type = CategoryType.EXPENSE,
        iconBackgroundColor = "#F44336",
        iconName = "restaurant",
        updatedOn = updated,
        createdOn = created,
    )
    private val transaction = TransactionEntity(
        id = "transaction-1",
        notes = "Lunch",
        categoryId = "category-1",
        fromAccountId = "account-1",
        type = TransactionType.EXPENSE,
        amount = 12.75,
        imagePath = "",
        createdOn = created,
        updatedOn = updated,
        toAccountId = null,
        fromCurrencyCode = "USD",
        toCurrencyCode = "USD",
    )

    @AfterTest
    fun deleteDirectory() {
        NSFileManager.defaultManager.removeItemAtPath(directory, error = null)
    }

    private suspend fun ExpenseManagerDatabase.insertSampleRows() {
        accountDao().insert(account)
        categoryDao().insert(category)
        transactionDao().insert(transaction)
    }

    @Test
    fun rowsReadBackUnchangedThroughTheDaos() = runTest {
        val database = createExpenseManagerDatabase({ "USD" }, directory)
        try {
            database.insertSampleRows()

            assertEquals(account, database.accountDao().findById(account.id))
            assertEquals(category, database.categoryDao().findById(category.id))
            assertEquals(transaction, database.transactionDao().findEntityById(transaction.id))
            val relation = database.transactionDao().getAllTransaction().first().single()
            assertEquals(transaction, relation.transactionEntity)
            assertEquals(category, relation.categoryEntity)
            assertEquals(account, relation.fromAccountEntity)
            assertNull(relation.toAccountEntity)
        } finally {
            database.close()
        }
    }

    @Test
    fun aFlowQueryEmitsRowsInsertedAfterItStarted() = runTest {
        val database = createExpenseManagerDatabase({ "USD" }, directory)
        try {
            val emptySeen = CompletableDeferred<Unit>()
            val firstWithRows = async {
                database.accountDao().getAccounts()
                    .onEach { if (it.isEmpty()) emptySeen.complete(Unit) }
                    .first { it.isNotEmpty() }
            }
            emptySeen.await()
            database.accountDao().insert(account)

            assertEquals(listOf(account), firstWithRows.await())
        } finally {
            database.close()
        }
    }

    @Test
    fun deletingAnAccountCascadesToItsTransactions() = runTest {
        val database = createExpenseManagerDatabase({ "USD" }, directory)
        try {
            database.insertSampleRows()

            database.accountDao().delete(account)

            assertNull(database.transactionDao().findEntityById(transaction.id))
            assertEquals(category, database.categoryDao().findById(category.id))
        } finally {
            database.close()
        }
    }

    @Test
    fun reopenedFileKeepsTheDataAtTheCurrentVersion() = runTest {
        createExpenseManagerDatabase({ "USD" }, directory).apply {
            insertSampleRows()
            close()
        }
        assertTrue(NSFileManager.defaultManager.fileExistsAtPath("$directory/$DATABASE_NAME"))

        val reopened = createExpenseManagerDatabase({ "USD" }, directory)
        try {
            assertEquals(transaction, reopened.transactionDao().findEntityById(transaction.id))
            val version = reopened.useReaderConnection { connection ->
                connection.usePrepared("PRAGMA user_version") { statement ->
                    statement.step()
                    statement.getLong(0)
                }
            }
            assertEquals(DATABASE_VERSION.toLong(), version)
        } finally {
            reopened.close()
        }
    }
}
