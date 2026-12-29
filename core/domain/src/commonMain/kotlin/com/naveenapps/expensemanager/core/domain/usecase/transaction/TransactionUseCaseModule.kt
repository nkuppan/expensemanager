package com.naveenapps.expensemanager.core.domain.usecase.transaction

import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * The scope of the shared period query ([GetTransactionWithFilterUseCase]). Declared before the
 * module: `module { }` runs its declarations at once, so a qualifier below it would still be null.
 */
val TransactionSharingScope: Qualifier = named("TransactionSharingScope")

val TransactionUseCaseModule = module {
    single {
        GetExportTransactionsUseCase(
            accountRepository = get(),
            categoryRepository = get(),
            transactionRepository = get(),
            getDateRangeByTypeUseCase = get(),
        )
    }
    single {
        GetIncomeAmountUseCase(
            getTransactionWithFilterUseCase = get(),
        )
    }
    single { AddTransactionUseCase(repository = get()) }
    single {
        GetSpendingInsightsUseCase(
            getTransactionWithFilterUseCase = get(),
            categoryRepository = get(),
            dispatchers = get(),
        )
    }
    single {
        GetPeriodComparisonUseCase(
            getTransactionWithFilterUseCase = get(),
            categoryRepository = get(),
            dispatchers = get(),
        )
    }
    single { DeleteTransactionUseCase(repository = get()) }
    single { FindTransactionByIdUseCase(repository = get()) }
    single { GetFrequentTransactionsUseCase(repository = get()) }
    single { GetPayeeSuggestionsUseCase(repository = get()) }
    single {
        GetAmountStateUseCase(
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            getIncomeAmountUseCase = get(),
            getExpenseAmountUseCase = get(),
            dispatchers = get(),
        )
    }
    single {
        GetAverageDataUseCase(
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            getTransactionWithFilterUseCase = get(),
            getDateRangeUseCase = get(),
            calendarWeeksRepository = get(),
            dispatcher = get(),
        )
    }
    single {
        GetChartDataUseCase(
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            getDateRangeUseCase = get(),
            getTransactionGroupTypeUseCase = get(),
            getTransactionWithFilterUseCase = get(),
            dispatcher = get(),
        )
    }
    single { GetExpenseAmountUseCase(getTransactionWithFilterUseCase = get()) }
    single {
        GetTransactionGroupByCategoryUseCase(
            getAllCategoryUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            getTransactionWithFilterUseCase = get(),
            appCoroutineDispatchers = get(),
        )
    }
    // Lives as long as the app: the shared period query outlives any one screen. Named, so a graph
    // that stops (iOS tests) can stop the query before the database closes.
    single<CoroutineScope>(TransactionSharingScope) {
        CoroutineScope(SupervisorJob() + get<AppCoroutineDispatchers>().io)
    } onClose { it?.cancel() }
    single {
        GetTransactionWithFilterUseCase(
            accountRepository = get(),
            categoryRepository = get(),
            settingsRepository = get(),
            getDateRangeUseCase = get(),
            getSelectedTagsUseCase = get(),
            transactionRepository = get(),
            sharingScope = get(TransactionSharingScope),
        )
    }
    single { UpdateTransactionUseCase(get()) }
}
