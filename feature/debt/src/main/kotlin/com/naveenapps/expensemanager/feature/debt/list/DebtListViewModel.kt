package com.naveenapps.expensemanager.feature.debt.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.debt.DebtLedger
import com.naveenapps.expensemanager.core.domain.usecase.debt.GetDebtBalancesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.model.DebtEntryKind
import com.naveenapps.expensemanager.core.model.milliToDouble
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.feature.debt.DebtStatus
import com.naveenapps.expensemanager.feature.debt.debtStatusOf
import com.naveenapps.expensemanager.feature.debt.isOverdue
import kotlin.math.abs
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

data class DebtPersonRow(
    val id: String,
    val name: String,
    val status: DebtStatus,
    /** The open balance, formatted without a sign (the status says which way). */
    val amount: String,
    val dueDate: Instant?,
    val isOverdue: Boolean,
)

/** Which people the list shows, by which way their balance goes. */
enum class DebtFilter {
    ALL,

    /** People who owe the user (positive balance). */
    OWES_YOU,

    /** People the user owes (negative balance). */
    YOU_OWE,
}

data class DebtListState(
    val isLoaded: Boolean = false,
    val toGet: String = "",
    val toGive: String = "",
    /** Everyone in the ledger; the totals and the empty state go by this. */
    val people: List<DebtPersonRow> = emptyList(),
    val filter: DebtFilter = DebtFilter.ALL,
    /** The search box replaces the filter chips while true (top bar search icon). */
    val isSearching: Boolean = false,
    /** Name search, typed by the user; cleared when the search box closes. */
    val query: String = "",
    /** [people] narrowed by [filter] and [query]: what the list shows. */
    val visiblePeople: List<DebtPersonRow> = emptyList(),
)

sealed class DebtListAction {
    data object ClosePage : DebtListAction()
    data class OpenPerson(val id: String) : DebtListAction()
    data class AddEntry(val kind: DebtEntryKind) : DebtListAction()
    data class SelectFilter(val filter: DebtFilter) : DebtListAction()
    data class Search(val query: String) : DebtListAction()

    /** Open the search box, or close it and clear the search. */
    data object ToggleSearch : DebtListAction()
}

/** The rows matching [debtFilter] whose name contains [query] (case-insensitive; blank matches all). */
internal fun List<DebtPersonRow>.filterPeople(debtFilter: DebtFilter, query: String): List<DebtPersonRow> {
    val text = query.trim()
    return filter { row ->
        val matchesFilter = when (debtFilter) {
            DebtFilter.ALL -> true
            DebtFilter.OWES_YOU -> row.status == DebtStatus.OWES_YOU
            DebtFilter.YOU_OWE -> row.status == DebtStatus.YOU_OWE
        }
        matchesFilter && (text.isEmpty() || row.name.contains(text, ignoreCase = true))
    }
}

/** People & debts: everyone with their open balance, plus what the user gets / gives in total. */
class DebtListViewModel(
    getDebtBalancesUseCase: GetDebtBalancesUseCase,
    getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val appComposeNavigator: AppComposeNavigator,
) : ViewModel() {

    private val _state = MutableStateFlow(DebtListState())
    val state = _state.asStateFlow()

    init {
        combine(getDebtBalancesUseCase(), getCurrencyUseCase()) { balances, currency ->
            fun format(milli: Long): String = getFormattedAmountUseCase(abs(milli).milliToDouble(), currency).amountString.orEmpty()
            val totals = DebtLedger.totals(balances)
            Triple(
                format(totals.toGetMilli),
                format(totals.toGiveMilli),
                balances.map { balance ->
                    DebtPersonRow(
                        id = balance.person.id,
                        name = balance.person.name,
                        status = debtStatusOf(balance.balanceMilli),
                        amount = format(balance.balanceMilli),
                        dueDate = balance.dueDate,
                        isOverdue = isOverdue(balance.dueDate),
                    )
                },
            )
        }.onEach { (toGet, toGive, people) ->
            _state.update {
                it.copy(
                    isLoaded = true,
                    toGet = toGet,
                    toGive = toGive,
                    people = people,
                    visiblePeople = people.filterPeople(it.filter, it.query),
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun updateFilter(filter: DebtFilter = _state.value.filter, query: String = _state.value.query) {
        _state.update {
            it.copy(filter = filter, query = query, visiblePeople = it.people.filterPeople(filter, query))
        }
    }

    fun processAction(action: DebtListAction) {
        when (action) {
            DebtListAction.ClosePage -> appComposeNavigator.popBackStack()

            is DebtListAction.OpenPerson -> appComposeNavigator.navigate(ExpenseManagerScreens.DebtPerson(action.id))

            is DebtListAction.AddEntry -> appComposeNavigator.navigate(
                ExpenseManagerScreens.DebtEntry(kind = action.kind.name),
            )

            is DebtListAction.SelectFilter -> updateFilter(filter = action.filter)

            is DebtListAction.Search -> updateFilter(query = action.query)

            DebtListAction.ToggleSearch -> {
                val searching = !_state.value.isSearching
                _state.update { it.copy(isSearching = searching) }
                if (!searching) updateFilter(query = "")
            }
        }
    }
}
