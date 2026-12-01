package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.CheckAccountValidationUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.DeleteAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.FindAccountByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.GetAccountDeleteImpactUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.UpdateAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.account.UpdateAllAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.AddBudgetUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.DeleteBudgetUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.FindBudgetByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.GetBudgetTransactionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.UpdateBudgetUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.AddCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.DeleteCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.FindCategoryByIdFlowUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.FindCategoryByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.GetCategoryByNameUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.UpdateCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.SaveCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.GetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.GetPreloadStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.PreloadDefaultDataUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.SetOnboardingStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.SetPreloadStatusUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.DeleteTransactionUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.FindTransactionByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetFrequentTransactionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetPayeeSuggestionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.UpdateTransactionUseCase
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.repository.AccountRepository
import com.naveenapps.expensemanager.core.repository.BudgetRepository
import com.naveenapps.expensemanager.core.repository.CategoryRepository
import com.naveenapps.expensemanager.core.repository.CurrencyRepository
import com.naveenapps.expensemanager.core.repository.DebtRepository
import com.naveenapps.expensemanager.core.repository.RecurringTransactionRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.repository.TransactionListFilterRepository
import com.naveenapps.expensemanager.core.repository.TransactionRepository
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatRepository
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.runBlocking
import org.koin.core.annotation.KoinInternalApi
import org.koin.mp.KoinPlatform
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory

/**
 * The iOS Koin graph on the simulator (OpenSpec change wire-koin-for-ios, design D7): what iOS must
 * resolve today, the default data, and a real round trip through the database and the stores.
 * Each test gets a fresh folder; Koin is stopped after each (one DataStore per file).
 */
@OptIn(ExperimentalUuidApi::class)
class IosKoinGraphTest {

    private lateinit var directory: String

    @BeforeTest
    fun createDirectory() {
        directory = NSTemporaryDirectory() + "koin-graph-" + Uuid.random().toString()
    }

    @OptIn(ExperimentalForeignApi::class)
    @AfterTest
    fun stopAndClean() {
        SharedApp.stop()
        NSFileManager.defaultManager.removeItemAtPath(directory, error = null)
    }

    @Test
    fun theListedDefinitionsResolve() {
        SharedApp.startIn(directory)
        val koin = KoinPlatform.getKoin()

        val failures = MUST_RESOLVE.mapNotNull { type ->
            runCatching { koin.get<Any>(type) }.exceptionOrNull()?.let { "${type.simpleName}: $it" }
        }

        assertEquals(emptyList(), failures)
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun reportsWhichUseCasesNeedAnIosRepositoryStill() {
        SharedApp.startIn(directory)
        val koin = KoinPlatform.getKoin()

        val missing = koin.instanceRegistry.instances.values
            .map { it.beanDefinition.primaryType }
            .filter { it.simpleName.orEmpty().endsWith("UseCase") }
            .distinct()
            .filter { type -> runCatching { koin.get<Any>(type) }.isFailure }
            .mapNotNull { it.simpleName }
            .sorted()

        // Informational: the roadmap lists these until their repositories exist on iOS.
        println("USE_CASES_NOT_ON_IOS_YET ${missing.size} $missing")
        assertTrue(MUST_RESOLVE.none { it.simpleName in missing })
    }

    @Test
    fun defaultDataIsSeededOnce() = runBlocking {
        SharedApp.startIn(directory)
        SharedApp.stop()
        SharedApp.startIn(directory)

        val summary = SmokeData().summary()

        assertEquals(11, summary.categoryCount)
        // Accounts are ordered by `sequence`, which the defaults leave equal: compare as a set.
        assertEquals(setOf("Cash", "Card-xxx", "Bank Account"), summary.accounts.map { it.name }.toSet())
        assertEquals(3, summary.accounts.size)
        assertEquals(0, summary.transactionCount)
    }

    @Test
    fun dataSurvivesARestart() = runBlocking {
        SharedApp.startIn(directory)
        val accountId = SmokeData().addAccount("Wallet", 100.0)
        SmokeData().addExpense(accountId, 25.0, "Coffee")
        SharedApp.stop()

        SharedApp.startIn(directory)
        val summary = SmokeData().summary()

        val wallet = summary.accounts.single { it.id == accountId }
        assertEquals("Wallet", wallet.name)
        assertEquals(75.0, wallet.balance)
        assertEquals(1, summary.transactionCount)
        assertEquals(4, summary.accounts.size)
    }

    private companion object {
        val MUST_RESOLVE: List<KClass<*>> = listOf(
            AppCoroutineDispatchers::class,
            NumberFormatRepository::class,
            AccountRepository::class,
            BudgetRepository::class,
            CategoryRepository::class,
            CurrencyRepository::class,
            DebtRepository::class,
            RecurringTransactionRepository::class,
            ReminderTimeRepository::class,
            SettingsRepository::class,
            TransactionListFilterRepository::class,
            TransactionRepository::class,
            AddAccountUseCase::class,
            CheckAccountValidationUseCase::class,
            DeleteAccountUseCase::class,
            FindAccountByIdUseCase::class,
            GetAccountDeleteImpactUseCase::class,
            GetAllAccountsUseCase::class,
            UpdateAccountUseCase::class,
            UpdateAllAccountUseCase::class,
            AddCategoryUseCase::class,
            DeleteCategoryUseCase::class,
            FindCategoryByIdFlowUseCase::class,
            FindCategoryByIdUseCase::class,
            GetAllCategoryUseCase::class,
            GetCategoryByNameUseCase::class,
            UpdateCategoryUseCase::class,
            AddTransactionUseCase::class,
            DeleteTransactionUseCase::class,
            FindTransactionByIdUseCase::class,
            GetFrequentTransactionsUseCase::class,
            GetPayeeSuggestionsUseCase::class,
            UpdateTransactionUseCase::class,
            AddBudgetUseCase::class,
            DeleteBudgetUseCase::class,
            FindBudgetByIdUseCase::class,
            GetBudgetTransactionsUseCase::class,
            UpdateBudgetUseCase::class,
            GetOnboardingStatusUseCase::class,
            SetOnboardingStatusUseCase::class,
            GetPreloadStatusUseCase::class,
            SetPreloadStatusUseCase::class,
            PreloadDefaultDataUseCase::class,
            GetCurrencyUseCase::class,
            GetDefaultCurrencyUseCase::class,
            GetFormattedAmountUseCase::class,
            SaveCurrencyUseCase::class,
        )
    }
}
