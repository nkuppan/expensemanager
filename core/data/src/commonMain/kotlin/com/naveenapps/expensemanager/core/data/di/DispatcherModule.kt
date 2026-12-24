package com.naveenapps.expensemanager.core.data.di

import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.dsl.module

/** The app's dispatchers, the same on every platform (moved from core:common). */
val DispatcherModule = module {
    single {
        AppCoroutineDispatchers(
            main = Dispatchers.Main,
            io = Dispatchers.IO,
            computation = Dispatchers.Default,
        )
    }
}
