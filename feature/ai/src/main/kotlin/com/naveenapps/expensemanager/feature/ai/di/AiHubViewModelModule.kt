package com.naveenapps.expensemanager.feature.ai.di

import com.naveenapps.expensemanager.feature.ai.AiGuideViewModel
import com.naveenapps.expensemanager.feature.ai.AiHubViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val AiHubViewModelModule = module {
    viewModel {
        AiHubViewModel(
            savedStateHandle = get(),
            reportUseCase = get(),
            adviceUseCase = get(),
            chatReplyUseCase = get(),
        )
    }
    viewModel {
        AiGuideViewModel(
            setCompletedUseCase = get(),
            navigator = get(),
        )
    }
}
