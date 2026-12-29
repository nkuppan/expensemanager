package com.naveenapps.expensemanager.feature.tag.di

import com.naveenapps.expensemanager.feature.tag.TagListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val TagViewModelModule = module {
    viewModel {
        TagListViewModel(
            getTagUsageUseCase = get(),
            createTagUseCase = get(),
            renameTagUseCase = get(),
            deleteTagUseCase = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
        )
    }
}
