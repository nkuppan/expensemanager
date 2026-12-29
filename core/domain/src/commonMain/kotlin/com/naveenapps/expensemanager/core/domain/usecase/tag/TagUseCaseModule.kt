package com.naveenapps.expensemanager.core.domain.usecase.tag

import org.koin.dsl.module

val TagUseCaseModule = module {
    single { GetTagsUseCase(tagRepository = get()) }
    single { GetTagUsageUseCase(tagRepository = get()) }
    single { CreateTagUseCase(tagRepository = get()) }
    single { RenameTagUseCase(tagRepository = get()) }
    single { DeleteTagUseCase(tagRepository = get()) }
}
