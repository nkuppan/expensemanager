package com.naveenapps.expensemanager.feature.category.di

import org.koin.dsl.module

val CategoryViewModelModule = module {
    includes(CategorySharedViewModelModule)
}
