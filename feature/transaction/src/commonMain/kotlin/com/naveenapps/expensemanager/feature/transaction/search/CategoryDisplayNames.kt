package com.naveenapps.expensemanager.feature.transaction.search

import com.naveenapps.expensemanager.core.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * The name each category is shown with, so search can match what the user actually sees. Built-in
 * categories store an English name and are displayed translated (their `defaultKey`).
 */
fun interface CategoryDisplayNames {

    /** A name lookup, re-emitted whenever the app's language changes. */
    fun lookup(): Flow<(Category) -> String>

    companion object {
        /** Stored names only (built-in categories in English). For tests and previews. */
        val Stored = CategoryDisplayNames { flowOf { category: Category -> category.name } }
    }
}
