package com.naveenapps.expensemanager.feature.budget.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.common.R as CommonR
import com.naveenapps.expensemanager.core.domain.usecase.account.FindAccountByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.AddBudgetUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.DeleteBudgetUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.FindBudgetByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.budget.UpdateBudgetUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.FindCategoryByIdUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.FormatAmountInCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.naveenapps.expensemanager.core.foundation.monthAndYearKeyToLocalDate
import com.naveenapps.expensemanager.core.foundation.toMonthAndYearKey
import com.naveenapps.expensemanager.core.foundation.toYearKey
import com.naveenapps.expensemanager.core.foundation.yearKeyToLocalDate
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.Budget
import com.naveenapps.expensemanager.core.model.BudgetPeriod
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.TextFieldValue
import com.naveenapps.expensemanager.core.model.toAccountUiModel
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerArgsNames
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import com.naveenapps.expensemanager.core.settings.domain.repository.NumberFormatRepository
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

class BudgetCreateViewModel(
    savedStateHandle: SavedStateHandle,
    getCurrencyUseCase: GetCurrencyUseCase,
    getDefaultCurrencyUseCase: GetDefaultCurrencyUseCase,
    private val findBudgetByIdUseCase: FindBudgetByIdUseCase,
    private val findAccountByIdUseCase: FindAccountByIdUseCase,
    private val findCategoryByIdUseCase: FindCategoryByIdUseCase,
    private val addBudgetUseCase: AddBudgetUseCase,
    private val updateBudgetUseCase: UpdateBudgetUseCase,
    private val deleteBudgetUseCase: DeleteBudgetUseCase,
    private val appComposeNavigator: AppComposeNavigator,
    private val numberFormatRepository: NumberFormatRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val formatAmountInCurrencyUseCase: FormatAmountInCurrencyUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        BudgetCreateState(
            isLoading = true,
            name = TextFieldValue(
                value = "",
                valueError = false,
                onValueChange = this::setNameChange,
            ),
            amount = TextFieldValue(
                value = "",
                valueError = false,
                onValueChange = this::setAmountChange,
            ),
            month = TextFieldValue(
                value = Clock.System.now(),
                valueError = false,
                onValueChange = this::setDateChange,
            ),
            periodType = BudgetPeriod.MONTHLY,
            currency = getDefaultCurrencyUseCase.invoke(),
            isAllAccountSelected = true,
            selectedAccounts = emptyList(),
            isAllCategorySelected = true,
            selectedCategories = emptyList(),
            showDeleteButton = false,
            showDeleteDialog = false,
            showAccountSelectionDialog = false,
            showCategorySelectionDialog = false,
            showMonthSelection = false,
        ),
    )
    val state = _state.asStateFlow()

    // One-shot error messages (string resources) for the screen's snackbar. Save and delete
    // failures used to be ignored, so the screen just stayed open with no feedback.
    private val _errorMessage = Channel<Int>(Channel.BUFFERED)
    val errorMessage = _errorMessage.receiveAsFlow()

    private var budget: Budget? = null

    private val isNewBudget = savedStateHandle.get<String>(ExpenseManagerArgsNames.ID) == null

    init {
        if (isNewBudget) {
            // A new budget starts in the app's currency; the user may pick another before saving.
            viewModelScope.launch {
                val appCurrency = getCurrencyUseCase.invoke().first()
                _state.update { it.copy(currency = appCurrency) }
            }
        }

        // A new budget opened from Home's Annual tab starts as annual.
        savedStateHandle.get<String>(ExpenseManagerArgsNames.PERIOD)
            ?.let { name -> BudgetPeriod.entries.find { it.name == name } }
            ?.let { period -> _state.update { it.copy(periodType = period) } }
        readBudgetInfo(savedStateHandle.get<String>(ExpenseManagerArgsNames.ID))
    }

    private suspend fun updateBudgetInfo(budget: Budget) {
        this.budget = budget

        val accounts = budget.accounts.map {
            return@map when (val response = findAccountByIdUseCase.invoke(it)) {
                is Resource.Error -> null

                is Resource.Success -> {
                    val data = response.data
                    data.toAccountUiModel(
                        Amount(data.amount, currency = _state.value.currency),
                    )
                }
            }
        }.filterNotNull()

        val categories = budget.categories.map {
            return@map when (val response = findCategoryByIdUseCase.invoke(it)) {
                is Resource.Error -> null
                is Resource.Success -> response.data
            }
        }.filterNotNull()

        val loadedDate = if (budget.periodType == BudgetPeriod.YEARLY) {
            budget.selectedMonth.yearKeyToLocalDate()
        } else {
            budget.selectedMonth.monthAndYearKeyToLocalDate()
        }?.atStartOfDayIn(TimeZone.currentSystemDefault()) ?: Clock.System.now()

        val budgetCurrency = formatAmountInCurrencyUseCase.currencyFor(budget.currencyCode)

        _state.update { state ->
            state.copy(
                isLoading = false,
                currency = budgetCurrency,
                isCurrencyLocked = true,
                name = state.name.copy(value = budget.name.orEmpty()),
                amount = state.amount.copy(value = numberFormatRepository.formatForEditing(budget.amount)),
                month = state.month.copy(value = loadedDate),
                periodType = budget.periodType,
                // The saved selections. They used to be loaded and then wiped by emptyList()
                // here (and categories took the accounts' "all" flag), so editing a budget
                // forgot which categories and accounts it covered.
                isAllAccountSelected = budget.isAllAccountsSelected,
                selectedAccounts = accounts,
                isAllCategorySelected = budget.isAllCategoriesSelected,
                selectedCategories = categories,
                showDeleteButton = true,
            )
        }
    }

    private fun readBudgetInfo(budgetId: String?) {
        budgetId ?: return
        viewModelScope.launch {
            when (val response = findBudgetByIdUseCase.invoke(budgetId)) {
                is Resource.Error -> Unit

                is Resource.Success -> {
                    updateBudgetInfo(response.data)
                }
            }
        }
    }

    private fun deleteBudget() {
        viewModelScope.launch {
            budget?.let { budget ->
                when (val result = deleteBudgetUseCase.invoke(budget)) {
                    is Resource.Error -> {
                        analyticsRepository.logFailure(FAILED_DELETE, result.exception)
                        _state.update { it.copy(showDeleteDialog = false) }
                        _errorMessage.send(CommonR.string.error_delete_failed)
                    }

                    is Resource.Success -> {
                        analyticsRepository.logEvent(
                            AnalyticsEvents.BUDGET_DELETED,
                            mapOf(AnalyticsParams.TYPE to budget.periodType.name.lowercase()),
                        )
                        closePage()
                    }
                }
            }
        }
    }

    private fun saveOrUpdateBudget() {
        val date: Instant = _state.value.month.value
        val amount: Double? = numberFormatRepository.parseToDouble(_state.value.amount.value)

        var isError = false

        if (amount == null || amount == 0.0) {
            _state.update { it.copy(amount = it.amount.copy(valueError = true)) }
            isError = true
        }

        if (isError) {
            return
        }

        val categories = _state.value.selectedCategories.map { it.id }

        val accounts = _state.value.selectedAccounts.map { it.id }

        val periodType = _state.value.periodType
        val budget = Budget(
            id = budget?.id ?: UUID.randomUUID().toString(),
            name = _state.value.name.value.trim().ifEmpty { null },
            amount = amount ?: 0.0,
            selectedMonth = if (periodType == BudgetPeriod.YEARLY) {
                date.toYearKey()
            } else {
                date.toMonthAndYearKey()
            },
            periodType = periodType,
            categories = categories,
            accounts = accounts,
            isAllCategoriesSelected = _state.value.isAllCategorySelected,
            isAllAccountsSelected = _state.value.isAllAccountSelected,
            // Editing keeps the original creation date.
            createdOn = this.budget?.createdOn ?: Clock.System.now(),
            updatedOn = Clock.System.now(),
            currencyCode = _state.value.currency.code,
        )

        val isNewBudget = this@BudgetCreateViewModel.budget == null
        viewModelScope.launch {
            val response = if (this@BudgetCreateViewModel.budget != null) {
                updateBudgetUseCase(budget)
            } else {
                addBudgetUseCase(budget)
            }
            when (response) {
                is Resource.Error -> {
                    analyticsRepository.logFailure(FAILED_SAVE, response.exception)
                    _errorMessage.send(CommonR.string.error_save_failed)
                }

                is Resource.Success -> {
                    // Monthly / yearly, and how many categories and accounts (0 = all of them).
                    analyticsRepository.logEvent(
                        if (isNewBudget) AnalyticsEvents.BUDGET_CREATED else AnalyticsEvents.BUDGET_EDITED,
                        mapOf(
                            AnalyticsParams.TYPE to budget.periodType.name.lowercase(),
                            AnalyticsParams.CATEGORY_COUNT to
                                (if (budget.isAllCategoriesSelected) 0 else budget.categories.size).toString(),
                            AnalyticsParams.ACCOUNT_COUNT to
                                (if (budget.isAllAccountsSelected) 0 else budget.accounts.size).toString(),
                        ),
                    )
                    closePage()
                }
            }
        }
    }

    private fun setAmountChange(amount: String) {
        val amountValue = numberFormatRepository.parseToDouble(amount)
        _state.update {
            it.copy(
                amount = it.amount.copy(
                    value = amount,
                    valueError = amountValue == null || amountValue == 0.0,
                ),
            )
        }
    }

    private fun setNameChange(name: String) {
        _state.update { it.copy(name = it.name.copy(value = name.take(MAX_NAME_LENGTH))) }
    }

    private fun setDateChange(date: Instant) {
        _state.update {
            it.copy(
                month = it.month.copy(value = date),
                showMonthSelection = false,
            )
        }
    }

    private fun setPeriodType(periodType: BudgetPeriod) {
        _state.update { it.copy(periodType = periodType) }
    }

    private fun setAccounts(selectedAccounts: List<AccountUiModel>, isAllSelected: Boolean) {
        _state.update {
            it.copy(
                isAllAccountSelected = isAllSelected,
                selectedAccounts = selectedAccounts,
                showAccountSelectionDialog = false,
            )
        }
    }

    private fun setCategories(selectedCategories: List<Category>, isAllSelected: Boolean) {
        _state.update {
            it.copy(
                isAllCategorySelected = isAllSelected,
                selectedCategories = selectedCategories,
                showCategorySelectionDialog = false,
            )
        }
    }

    private fun closePage() {
        appComposeNavigator.popBackStack()
    }

    private fun closeAccountSelection() {
        _state.update {
            it.copy(
                showAccountSelectionDialog = false,
            )
        }
    }

    private fun openAccountSelection() {
        _state.update {
            it.copy(
                showAccountSelectionDialog = true,
            )
        }
    }

    private fun closeCategorySelection() {
        _state.update {
            it.copy(
                showCategorySelectionDialog = false,
            )
        }
    }

    private fun openCategorySelection() {
        _state.update {
            it.copy(
                showCategorySelectionDialog = true,
            )
        }
    }

    private fun closeDeleteDialog() {
        _state.update { it.copy(showDeleteDialog = false) }
    }

    private fun openDeleteDialog() {
        _state.update { it.copy(showDeleteDialog = true) }
    }

    private fun closeMonthSelection() {
        _state.update { it.copy(showMonthSelection = false) }
    }

    private fun openMonthSelection() {
        _state.update { it.copy(showMonthSelection = true) }
    }

    fun processAction(action: BudgetCreateAction) {
        when (action) {
            BudgetCreateAction.ClosePage -> closePage()

            BudgetCreateAction.OpenCurrencySelection -> if (!_state.value.isCurrencyLocked) {
                _state.update { it.copy(showCurrencySelection = true) }
            }

            BudgetCreateAction.DismissCurrencySelection ->
                _state.update { it.copy(showCurrencySelection = false) }

            is BudgetCreateAction.SelectCurrency -> if (!_state.value.isCurrencyLocked) {
                _state.update {
                    it.copy(currency = action.country.currency, showCurrencySelection = false)
                }
            }

            is BudgetCreateAction.SelectPeriodType -> setPeriodType(action.periodType)

            BudgetCreateAction.OpenAccountSelectionDialog -> openAccountSelection()

            BudgetCreateAction.CloseAccountSelectionDialog -> closeAccountSelection()

            BudgetCreateAction.OpenCategorySelectionDialog -> openCategorySelection()

            BudgetCreateAction.CloseCategorySelectionDialog -> closeCategorySelection()

            BudgetCreateAction.CloseDeleteDialog -> closeDeleteDialog()

            BudgetCreateAction.ShowDeleteDialog -> openDeleteDialog()

            BudgetCreateAction.Save -> saveOrUpdateBudget()

            BudgetCreateAction.Delete -> deleteBudget()

            is BudgetCreateAction.SelectAccounts -> setAccounts(
                action.accounts,
                action.isAllSelected,
            )

            is BudgetCreateAction.SelectCategories -> setCategories(
                action.categories,
                action.isAllSelected,
            )

            BudgetCreateAction.CloseMonthSelection -> closeMonthSelection()

            BudgetCreateAction.ShowMonthSelection -> openMonthSelection()
        }
    }

    companion object {
        private const val FAILED_SAVE = "budget_save"
        private const val FAILED_DELETE = "budget_delete"

        private const val DEFAULT_COLOR = "#43A546"
        private const val DEFAULT_ICON = "account_balance"
        private const val MAX_NAME_LENGTH = 40
    }
}
