package com.naveenapps.expensemanager.feature.about.di

import com.naveenapps.expensemanager.feature.about.licenses.OpenSourceLicensesRepository
import com.naveenapps.expensemanager.feature.about.licenses.RawResourceLicensesRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val AboutViewModelModule = module {
    includes(AboutSharedViewModelModule)
    // One instance, so the licence files are read once and shared by the list and detail screens.
    single<OpenSourceLicensesRepository> {
        RawResourceLicensesRepository(context = androidContext(), dispatchers = get())
    }
}
