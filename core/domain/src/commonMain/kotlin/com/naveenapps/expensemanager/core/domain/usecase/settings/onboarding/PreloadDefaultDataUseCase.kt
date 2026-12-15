package com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding

import com.naveenapps.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.AddCategoryUseCase

/**
 * Adds [BASE_CATEGORY_LIST] and [BASE_ACCOUNT_LIST] once per install, then sets the preload flag.
 * Returns true when it added them, false when they were already there.
 */
class PreloadDefaultDataUseCase(
    private val getPreloadStatusUseCase: GetPreloadStatusUseCase,
    private val setPreloadStatusUseCase: SetPreloadStatusUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val addAccountUseCase: AddAccountUseCase,
) {

    suspend operator fun invoke(): Boolean {
        if (getPreloadStatusUseCase()) {
            return false
        }
        BASE_CATEGORY_LIST.forEach { category -> addCategoryUseCase(category) }
        BASE_ACCOUNT_LIST.forEach { account -> addAccountUseCase(account) }
        setPreloadStatusUseCase(true)
        return true
    }
}
