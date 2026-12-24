package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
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

/** An account as Swift shows it. */
class SmokeAccount(val id: String, val name: String, val balance: Double)

/** What the smoke app's data screen lists. */
class SmokeSummary(val accounts: List<SmokeAccount>, val transactionCount: Int, val categoryCount: Int)

/**
 * The smoke app's data screen, through the shared use cases (design D6). Plain values in and out;
 * the suspend functions are `async throws` in Swift. Call [SharedApp.start] first.
 */
@OptIn(ExperimentalUuidApi::class)
class SmokeData : KoinComponent {

    private val addAccountUseCase: AddAccountUseCase by inject()
    private val getAllAccountsUseCase: GetAllAccountsUseCase by inject()
    private val getAllCategoryUseCase: GetAllCategoryUseCase by inject()
    private val getCurrencyUseCase: GetCurrencyUseCase by inject()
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
            currencyCode = getCurrencyUseCase().first().code,
        )
        addAccountUseCase(account).orThrow()
        return account.id
    }

    /** Adds an expense of [amount] from [accountId] in the first expense category. */
    @Throws(Exception::class)
    suspend fun addExpense(accountId: String, amount: Double, note: String) {
        val category = getAllCategoryUseCase().first().first { it.type == CategoryType.EXPENSE }
        val currencyCode = getAllAccountsUseCase().first().first { it.id == accountId }.currencyCode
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
            fromCurrencyCode = currencyCode,
            toCurrencyCode = currencyCode,
        )
        addTransactionUseCase(transaction).orThrow()
    }

    @Throws(Exception::class)
    suspend fun summary(): SmokeSummary = SmokeSummary(
        accounts = getAllAccountsUseCase().first().map { SmokeAccount(it.id, it.name, it.amount) },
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
