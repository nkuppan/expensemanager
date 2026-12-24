package com.naveenapps.expensemanager.feature.about.di

import com.naveenapps.expensemanager.feature.about.AboutUsViewModel
import com.naveenapps.expensemanager.feature.about.licenses.OpenSourceLicenseDetailViewModel
import com.naveenapps.expensemanager.feature.about.licenses.OpenSourceLicensesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** The view models; the licences repository is platform code (Android's is in AboutViewModelModule). */
val AboutSharedViewModelModule = module {
    viewModel {
        AboutUsViewModel(
            appComposeNavigator = get(),
            devicePropertyRepository = get(),
        )
    }
    viewModel {
        OpenSourceLicensesViewModel(
            repository = get(),
            appComposeNavigator = get(),
        )
    }
    viewModel {
        OpenSourceLicenseDetailViewModel(
            savedStateHandle = get(),
            repository = get(),
            appComposeNavigator = get(),
        )
    }
}
