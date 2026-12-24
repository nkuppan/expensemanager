package com.naveenapps.expensemanager.feature.category.di

import com.naveenapps.expensemanager.feature.category.create.CategoryCreateViewModel
import com.naveenapps.expensemanager.feature.category.details.CategoryDetailViewModel
import com.naveenapps.expensemanager.feature.category.list.CategoryListViewModel
import com.naveenapps.expensemanager.feature.category.selection.CategorySelectionViewModel
import com.naveenapps.expensemanager.feature.category.transaction.CategoryTransactionListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** The view models shared with iOS (all of them since move-category-transactions-to-common). */
val CategorySharedViewModelModule = module {
    viewModel {
        CategoryTransactionListViewModel(
            getTransactionGroupByCategoryUseCase = get(),
            appComposeNavigator = get(),
        )
    }
    viewModel {
        CategorySelectionViewModel(
            getCategoriesUseCase = get(),
        )
    }
    viewModel {
        CategoryCreateViewModel(
            savedStateHandle = get(),
            findCategoryByIdUseCase = get(),
            addCategoryUseCase = get(),
            updateCategoryUseCase = get(),
            deleteCategoryUseCase = get(),
            imageStorageRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        CategoryListViewModel(
            getAllCategoryUseCase = get(),
            appComposeNavigator = get(),
            settingsRepository = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        CategoryDetailViewModel(
            savedStateHandle = get(),
            getCurrencyUseCase = get(),
            findCategoryByIdFlowUseCase = get(),
            getTransactionWithFilterUseCase = get(),
            getFormattedAmountUseCase = get(),
            appComposeNavigator = get(),
        )
    }
}
