package com.naveenapps.expensemanager.appshell.demo

import com.naveenapps.expensemanager.core.repository.DemoDataRepository

/**
 * DEBUG BUILDS ONLY: backs Settings → Developer → "Load demo data". Android binds it from
 * app/src/debug, iOS when the Debug build turns it on (SharedApp.demoDataEnabled).
 */
class DemoDataRepositoryImpl(private val onError: (Throwable) -> Unit = {}) : DemoDataRepository {
    override suspend fun loadDemoData(months: Int): Result<Int> = runCatching {
        DemoDataSeeder().seed(currencyCode = null, language = null, months = months).transactions
    }.onFailure(onError)
}
