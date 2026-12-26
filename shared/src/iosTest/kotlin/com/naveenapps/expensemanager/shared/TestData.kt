package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.Transaction
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.repository.TransactionRepository
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** An account in [TestSummary]. */
class TestAccount(val id: String, val name: String, val balance: Double)

/** What the data tests check. */
class TestSummary(val accounts: List<TestAccount>, val transactionCount: Int, val categoryCount: Int)

/**
 * Adds and reads data through the shared use cases, for the iOS graph tests. It was the smoke
 * app's data screen (OpenSpec change wire-koin-for-ios, D6), moved here when the real app replaced
 * it (add-ios-app). Start the graph first.
 */
@OptIn(ExperimentalUuidApi::class)
class TestData : KoinComponent {

    private val addAccountUseCase: AddAccountUseCase by inject()
    private val getAllAccountsUseCase: GetAllAccountsUseCase by inject()
    private val getAllCategoryUseCase: GetAllCategoryUseCase by inject()
    private val addTransactionUseCase: AddTransactionUseCase by inject()
    private val transactionRepository: TransactionRepository by inject()

    /** Adds a regular account with [openingBalance]; returns its id. */
    @Throws(Exception::class)
    suspend fun addAccount(name: String, openingBalance: Double): String {
        val now = Clock.System.now()
        val account = Account(
            id = Uuid.random().toString(),
            name = name,
            type = AccountType.REGULAR,
            storedIcon = StoredIcon(name = "account_balance_wallet", backgroundColor = "#4CAF50"),
            createdOn = now,
            updatedOn = now,
            amount = openingBalance,
        )
        addAccountUseCase(account).orThrow()
        return account.id
    }

    /** Adds an expense of [amount] from [accountId] in the first expense category. */
    @Throws(Exception::class)
    suspend fun addExpense(accountId: String, amount: Double, note: String) {
        val category = getAllCategoryUseCase().first().first { it.type == CategoryType.EXPENSE }
        val now = Clock.System.now()
        val transaction = Transaction(
            id = Uuid.random().toString(),
            notes = note,
            categoryId = category.id,
            fromAccountId = accountId,
            toAccountId = null,
            amount = Amount(amount),
            imagePath = "",
            type = TransactionType.EXPENSE,
            createdOn = now,
            updatedOn = now,
        )
        addTransactionUseCase(transaction).orThrow()
    }

    @Throws(Exception::class)
    suspend fun summary(): TestSummary = TestSummary(
        accounts = getAllAccountsUseCase().first().map { TestAccount(it.id, it.name, it.amount) },
        transactionCount = transactionRepository.getAllTransaction().first()?.size ?: 0,
        categoryCount = getAllCategoryUseCase().first().size,
    )

    private fun Resource<Boolean>.orThrow() {
        when (this) {
            is Resource.Error -> throw exception
            is Resource.Success -> check(data) { "Not saved" }
        }
    }
}
