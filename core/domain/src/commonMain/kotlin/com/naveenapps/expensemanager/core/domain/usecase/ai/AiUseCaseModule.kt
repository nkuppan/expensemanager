package com.naveenapps.expensemanager.core.domain.usecase.ai

import org.koin.dsl.module

/** All AI use cases; included by the app's aggregate UseCaseModule. */
val AiUseCaseModule = module {
    single { GetAiConsentUseCase(get()) }
    single { RequireAiConsentUseCase(get()) }
    single { SetAiConsentUseCase(get(), get(), get()) }
    single { ClearAiDataUseCase(get(), get()) }
    single { TrackAiConsentShownUseCase(get()) }
    single { SuggestCategoryUseCase(get(), get(), get(), get(), get()) }
    single { GetAiTransactionDraftUseCase(get(), get(), get(), get()) }
    single { GetAiEntryModeUseCase(get()) }
    single { SetAiEntryModeUseCase(get()) }
    single { GetAiGuideStatusUseCase(get()) }
    single { SetAiGuideCompletedUseCase(get()) }
    single { GetAiMonthlyReportUseCase(get(), get(), get(), get(), get(), get(), get()) }
    single { GetAiBudgetAdviceUseCase(get(), get(), get(), get()) }
    single { GetAiChatReplyUseCase(get(), get(), get(), get(), get()) }
}
