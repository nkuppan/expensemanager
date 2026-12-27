package com.naveenapps.expensemanager.feature.transaction.search

import com.naveenapps.expensemanager.core.designsystem.ui.utils.defaultCategoryNames
import com.naveenapps.expensemanager.core.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Built-in categories as the app shows them, in the app's language (Compose resources), so search
 * matches what the user sees, as Android's LocalizedCategoryDisplayNames. iOS restarts the app when
 * its language changes in Settings, so one lookup per launch is enough.
 */
internal class IosCategoryDisplayNames : CategoryDisplayNames {
    override fun lookup(): Flow<(Category) -> String> = flow {
        val names = runCatching { defaultCategoryNames() }.getOrDefault(emptyMap())
        val displayName: (Category) -> String = { category -> category.defaultKey?.let { names[it] } ?: category.name }
        emit(displayName)
    }
}
