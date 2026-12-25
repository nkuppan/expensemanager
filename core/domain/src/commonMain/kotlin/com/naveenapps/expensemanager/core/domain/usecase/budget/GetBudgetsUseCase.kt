package com.naveenapps.expensemanager.core.domain.usecase.budget

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetTransactionWithFilterUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.toTransactionUIModel
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.Budget
import com.naveenapps.expensemanager.core.model.BudgetPeriod
import com.naveenapps.expensemanager.core.model.BudgetStatus
import com.naveenapps.expensemanager.core.model.BudgetTitle
import com.naveenapps.expensemanager.core.model.CategoryTransactionState
import com.naveenapps.expensemanager.core.model.TransactionUiItem
import com.naveenapps.expensemanager.core.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

class GetBudgetsUseCase(
    private val budgetRepository: BudgetRepository,
    private val getTransactionWithFilterUseCase: GetTransactionWithFilterUseCase,
    private val calculateBudgetUseCase: CalculateBudgetUseCase,
    private val appCoroutineDispatchers: AppCoroutineDispatchers,
) {
    operator fun invoke(): Flow<List<BudgetUiModel>> = combine(
        getTransactionWithFilterUseCase.invoke(),
        budgetRepository.getBudgets(),
    ) { _, budgets ->
        budgets.map { budget -> calculateBudgetUseCase(budget) }
    }.flowOn(appCoroutineDispatchers.computation)
}

fun Budget.toBudgetUiModel(
    title: BudgetTitle,
    budgetAmount: Amount,
    transactionAmount: Amount,
    percent: Float,
    transactions: List<TransactionUiItem>? = null,
) = BudgetUiModel(
    id = this.id,
    title = title,
    selectedMonth = this.selectedMonth,
    periodType = this.periodType,
    status = budgetStatus(percent),
    amount = budgetAmount,
    transactionAmount = transactionAmount,
    percent = percent,
    transactions = transactions,
)

/**
 * Share of the budget spent, in percent. A budget of 0 can't be divided by: anything spent
 * against it counts as 100% (over), nothing spent as 0%.
 */
fun budgetSpentPercent(spent: Double, budgetAmount: Double): Float = when {
    budgetAmount > 0.0 -> (spent / budgetAmount).toFloat() * 100
    spent > 0.0 -> 100f
    else -> 0f
}

/**
 * Status by share spent: safe up to 35%, watch up to 60%, risk up to 85%, over above. The UI shows
 * them green, light green, orange and red. (The old integer ranges left gaps, so e.g. 35.5% or
 * 60.4% showed red.)
 */
fun budgetStatus(percent: Float): BudgetStatus = when {
    percent <= 35f -> BudgetStatus.SAFE
    percent <= 60f -> BudgetStatus.WATCH
    percent <= 85f -> BudgetStatus.RISK
    else -> BudgetStatus.OVER
}

@Stable
data class BudgetUiModel(
    val id: String,
    val title: BudgetTitle,
    val selectedMonth: String,
    val periodType: BudgetPeriod = BudgetPeriod.MONTHLY,
    val status: BudgetStatus,
    val amount: Amount,
    val transactionAmount: Amount,
    val percent: Float,
    val transactions: List<TransactionUiItem>? = null,
    /** Spending includes other currencies, converted at today's rate. */
    val convertedAtCurrentRates: Boolean = false,
    /** Conversion is disabled and expenses in other currencies were left out of the spending. */
    val otherCurrenciesExcluded: Boolean = false,
    /** Spending per category (pie chart and list); only filled for a budget's details. */
    val categorySpending: CategoryTransactionState? = null,
)
