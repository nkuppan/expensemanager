package com.naveenapps.expensemanager.feature.about.di

import com.naveenapps.expensemanager.feature.about.licenses.IosLicensesRepository
import com.naveenapps.expensemanager.feature.about.licenses.OpenSourceLicensesRepository
import org.koin.dsl.module

/** iOS's licence list (OpenSpec change add-ios-open-source-licences); Android's is AboutViewModelModule. */
val AboutIosModule = module {
    single<OpenSourceLicensesRepository> { IosLicensesRepository() }
}
