package com.naveenapps.expensemanager.initializer

import android.content.Context
import androidx.startup.Initializer
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.di.open
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.SetRestoreCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.PreloadDefaultDataUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext

/** Seeds the default categories and accounts once (PreloadDefaultDataUseCase, shared with iOS). */
class PreloadDatabaseInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        val preloadDefaultDataUseCase: PreloadDefaultDataUseCase = GlobalContext.get().get()
        val database: ExpenseManagerDatabase = GlobalContext.get().get()
        val setRestoreCurrencyUseCase: SetRestoreCurrencyUseCase = GlobalContext.get().get()

        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
            // Open the database first, so a restored pre-multi-currency backup is migrated
            // (stamped with the currency the user gave for it) before that choice is cleared.
            withContext(Dispatchers.IO) { database.open() }
            // Any migration of a restored backup has run by now: the currency the user gave
            // for that backup must not apply to anything later.
            setRestoreCurrencyUseCase(null)
            preloadDefaultDataUseCase()
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = listOf(
        KoinInitializer::class.java,
    )
}
