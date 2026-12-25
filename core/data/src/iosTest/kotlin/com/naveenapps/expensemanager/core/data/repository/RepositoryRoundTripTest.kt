package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.createExpenseManagerDatabase
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.Budget
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.DebtEntry
import com.naveenapps.expensemanager.core.model.DebtEntryKind
import com.naveenapps.expensemanager.core.model.DebtPerson
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory

/**
 * The shared repositories on a real iOS database (OpenSpec change make-core-data-multiplatform,
 * design D4): domain models go in through the repositories and come back equal, through the
 * mappers, DateConverter and the DAOs' SQL.
 */
@OptIn(ExperimentalForeignApi::class)
class RepositoryRoundTripTest {

    private val directory = NSTemporaryDirectory().trimEnd('/') + "/repositories-" + Uuid.random().toString()
    private lateinit var database: ExpenseManagerDatabase
    private val dispatchers = AppCoroutineDispatchers(main = Dispatchers.Default, io = Dispatchers.Default, computation = Dispatchers.Default)

    private val created = Instant.fromEpochMilliseconds(1_764_000_000_123)
    private val updated = Instant.fromEpochMilliseconds(1_764_086_400_456)

    private val wallet = Account("wallet", "Wallet", AccountType.REGULAR, StoredIcon("payments", "#43A546"), created, updated, sequence = 0, amount = 100.0, currencyCode = "USD")
    private val card = Account("card", "Card", AccountType.CREDIT, StoredIcon("credit_card", "#2196F3"), created, updated, sequence = 1, amount = -20.0, creditLimit = 500.0, currencyCode = "USD")
    private val food = Category("food", "Food", CategoryType.EXPENSE, StoredIcon("restaurant", "#F44336"), created, updated)
    private val salary = Category("salary", "Salary", CategoryType.INCOME, StoredIcon("work", "#4CAF50"), created, updated, defaultKey = "salary")
    private val lunch = Transaction(
        id = "lunch",
        notes = "Lunch",
        categoryId = "food",
        fromAccountId = "wallet",
        toAccountId = null,
        amount = Amount(12.75),
        imagePath = "",
        type = TransactionType.EXPENSE,
        createdOn = created,
        updatedOn = updated,
        fromCurrencyCode = "USD",
        toCurrencyCode = "USD",
    )

    @BeforeTest
    fun openDatabase() {
        database = createExpenseManagerDatabase({ "USD" }, directory)
    }

    @AfterTest
    fun closeDatabase() {
        database.close()
        NSFileManager.defaultManager.removeItemAtPath(directory, error = null)
    }

    private fun accounts() = AccountRepositoryImpl(database.accountDao(), dispatchers)

    private fun categories() = CategoryRepositoryImpl(database.categoryDao(), dispatchers)

    private fun transactions() = TransactionRepositoryImpl(database.transactionDao(), database.accountDao(), database.categoryDao(), dispatchers)

    @Suppress("UNCHECKED_CAST")
    private fun <T> Resource<T>.data(): T = assertIs<Resource.Success<*>>(this, "expected success, was $this").data as T

    @Test
    fun accountsAndCategoriesReadBackEqual() = runTest {
        listOf(wallet, card).forEach { assertEquals(true, accounts().addAccount(it).data()) }
        listOf(food, salary).forEach { assertEquals(true, categories().addCategory(it).data()) }

        assertEquals(listOf(wallet, card), accounts().getAccounts().first())
        assertEquals(card, accounts().findAccount("card").data())
        assertEquals(salary, categories().findCategory("salary").data())
        assertEquals(setOf(food, salary), categories().getCategories().first().toSet())
    }

    @Test
    fun aTransactionReadsBackWithItsAccountAndCategoryAndMovesTheBalance() = runTest {
        accounts().addAccount(wallet).data()
        categories().addCategory(food).data()

        assertEquals(true, transactions().addTransaction(lunch).data())

        val saved = transactions().findTransactionById("lunch").data()
        assertEquals(lunch, saved.copy(category = lunch.category, fromAccount = lunch.fromAccount))
        assertEquals(food, saved.category)
        assertEquals(87.25, accounts().findAccount("wallet").data().amount)
    }

    @Test
    fun aFilteredQueryFindsTheTransactionOnlyInsideItsRange() = runTest {
        accounts().addAccount(wallet).data()
        categories().addCategory(food).data()
        transactions().addTransaction(lunch).data()
        val start = (created - 1.days).toEpochMilliseconds()
        val end = (created + 1.days).toEpochMilliseconds()
        val types = CategoryType.entries.map { it.ordinal }

        val inRange = transactions().getFilteredTransaction(listOf("wallet"), listOf("food"), types, start, end).first().orEmpty()
        val otherCategory = transactions().getFilteredTransaction(listOf("wallet"), listOf("salary"), types, start, end).first().orEmpty()
        val later = transactions().getFilteredTransaction(listOf("wallet"), listOf("food"), types, end, end + 1.days.inWholeMilliseconds).first().orEmpty()

        assertEquals(listOf("lunch"), inRange.map { it.id })
        assertEquals(food, inRange.single().category)
        assertEquals("wallet", inRange.single().fromAccount.id)
        assertEquals(emptyList(), otherCategory)
        assertEquals(emptyList(), later)
    }

    @Test
    fun aBudgetWithAccountsAndCategoriesReadsBackEqual() = runTest {
        listOf(wallet, card).forEach { accounts().addAccount(it).data() }
        listOf(food, salary).forEach { categories().addCategory(it).data() }
        val budgets = BudgetRepositoryImpl(database.budgetDao(), dispatchers)
        val budget = Budget(
            id = "groceries",
            name = "Groceries",
            amount = 400.0,
            selectedMonth = "11/2026",
            categories = listOf("food", "salary"),
            accounts = listOf("wallet", "card"),
            isAllAccountsSelected = false,
            isAllCategoriesSelected = false,
            createdOn = created,
            updatedOn = updated,
            currencyCode = "USD",
        )

        assertEquals(true, budgets.addBudget(budget).data())

        val saved = budgets.findBudgetById("groceries").data()
        // The link rows come back newest first; their order carries no meaning.
        assertEquals(budget.copy(categories = emptyList(), accounts = emptyList()), saved.copy(categories = emptyList(), accounts = emptyList()))
        assertEquals(budget.categories.toSet(), saved.categories.toSet())
        assertEquals(budget.accounts.toSet(), saved.accounts.toSet())
        assertEquals(listOf("groceries"), budgets.getBudgets().first().map { it.id })
    }

    @Test
    fun aDebtPersonAndEntryReadBackEqual() = runTest {
        accounts().addAccount(wallet).data()
        val debts = DebtRepositoryImpl(database.debtDao(), dispatchers)
        val ravi = DebtPerson("ravi", "Ravi", created, updated)
        val lent = DebtEntry(
            id = "lent-1",
            personId = "ravi",
            kind = DebtEntryKind.LENT,
            amountMilli = 2_500_000,
            accountId = "wallet",
            date = created,
            dueDate = created + 30.days,
            note = "Train tickets",
            createdOn = created,
            updatedOn = updated,
        )

        debts.savePerson(ravi)
        debts.addEntry(lent)

        assertEquals(ravi, debts.findPerson("ravi"))
        assertEquals(lent, debts.findEntry("lent-1"))
        assertEquals(listOf(lent), debts.getEntries("ravi").first())
    }
}
