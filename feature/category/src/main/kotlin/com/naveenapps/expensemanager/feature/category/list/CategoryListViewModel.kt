package com.naveenapps.expensemanager.feature.category.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.repository.logSettingChanged
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryListViewModel(
    getAllCategoryUseCase: GetAllCategoryUseCase,
    private val appComposeNavigator: AppComposeNavigator,
    private val settingsRepository: SettingsRepository,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private var defaultExpenseCategoryId: String? = null
    private var defaultIncomeCategoryId: String? = null

    private val _state = MutableStateFlow(
        CategoryListState(
            categories = emptyList(),
            filteredCategories = emptyList(),
            selectedTab = CategoryTabItems.Expense,
            tabs = CategoryTabItems.entries,
        ),
    )
    val state = _state.asStateFlow()

    init {
        combine(
            getAllCategoryUseCase.invoke(),
            settingsRepository.getDefaultExpenseCategory(),
            settingsRepository.getDefaultIncomeCategory(),
        ) { categories, expenseId, incomeId ->
            defaultExpenseCategoryId = expenseId
            defaultIncomeCategoryId = incomeId
            updateCategories(categories, _state.value.selectedTab)
        }.launchIn(viewModelScope)
    }

    private fun updateCategories(
        totalCategories: List<Category>,
        categoryType: CategoryTabItems,
    ) {
        val filteredCategories = totalCategories.filter { it.type == categoryType.categoryType }
        val defaultId = when (categoryType) {
            CategoryTabItems.Expense -> defaultExpenseCategoryId
            CategoryTabItems.Income -> defaultIncomeCategoryId
        }
        // Same fallback as the new-transaction form: the first one when none is saved or it was deleted.
        val defaultCategory = filteredCategories.find { it.id == defaultId } ?: filteredCategories.firstOrNull()
        _state.update {
            it.copy(
                defaultCategory = defaultCategory,
                categories = totalCategories,
                filteredCategories = filteredCategories,
                selectedTab = categoryType,
            )
        }
    }

    private fun openCreateScreen(categoryId: String? = null) {
        appComposeNavigator.navigate(
            ExpenseManagerScreens.CategoryCreate(categoryId),
        )
    }

    private fun closePage() {
        appComposeNavigator.popBackStack()
    }

    private fun setCategoryType(categoryType: CategoryTabItems) {
        updateCategories(_state.value.categories, categoryType)
    }

    private fun selectDefault(category: Category) {
        viewModelScope.launch {
            val isExpense = category.type == CategoryTabItems.Expense.categoryType
            val result = if (isExpense) {
                settingsRepository.setDefaultExpenseCategory(category.id)
            } else {
                settingsRepository.setDefaultIncomeCategory(category.id)
            }
            if (result is Resource.Success && result.data) {
                // Same event as Settings → Preferences; never the category's name.
                analyticsRepository.logSettingChanged(
                    if (isExpense) "default_expense_category" else "default_income_category",
                    "changed",
                )
            }
        }
    }

    fun processAction(action: CategoryListAction) {
        when (action) {
            CategoryListAction.ClosePage -> closePage()
            CategoryListAction.Create -> openCreateScreen()
            is CategoryListAction.Edit -> openCreateScreen(action.item.id)
            is CategoryListAction.ChangeCategory -> setCategoryType(action.type)
            is CategoryListAction.SelectDefault -> selectDefault(action.item)
        }
    }
}
