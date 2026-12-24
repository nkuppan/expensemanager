package com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding

import com.naveenapps.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.AddCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import kotlinx.coroutines.flow.first

/**
 * Adds [BASE_CATEGORY_LIST] and [BASE_ACCOUNT_LIST] once per install, then sets the preload flag.
 * Returns true when it added them, false when they were already there.
 */
class PreloadDefaultDataUseCase(
    private val getPreloadStatusUseCase: GetPreloadStatusUseCase,
    private val setPreloadStatusUseCase: SetPreloadStatusUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val addAccountUseCase: AddAccountUseCase,
    private val getCurrencyUseCase: GetCurrencyUseCase,
) {

    suspend operator fun invoke(): Boolean {
        if (getPreloadStatusUseCase()) {
            return false
        }
        BASE_CATEGORY_LIST.forEach { category -> addCategoryUseCase(category) }
        // The currency the onboarding screen shows these accounts in; onboarding re-stamps them if
        // the user picks a different main currency there.
        val currencyCode = getCurrencyUseCase().first().code
        BASE_ACCOUNT_LIST.forEach { account -> addAccountUseCase(account.copy(currencyCode = currencyCode)) }
        setPreloadStatusUseCase(true)
        return true
    }
}
