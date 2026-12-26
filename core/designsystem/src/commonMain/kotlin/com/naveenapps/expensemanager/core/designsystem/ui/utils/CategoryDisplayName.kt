package com.naveenapps.expensemanager.core.designsystem.ui.utils

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.category_clothing
import com.naveenapps.expensemanager.core.designsystem.resources.category_coupons
import com.naveenapps.expensemanager.core.designsystem.resources.category_entertainment
import com.naveenapps.expensemanager.core.designsystem.resources.category_food
import com.naveenapps.expensemanager.core.designsystem.resources.category_gift
import com.naveenapps.expensemanager.core.designsystem.resources.category_health
import com.naveenapps.expensemanager.core.designsystem.resources.category_leisure
import com.naveenapps.expensemanager.core.designsystem.resources.category_salary
import com.naveenapps.expensemanager.core.designsystem.resources.category_shopping
import com.naveenapps.expensemanager.core.designsystem.resources.category_transportation
import com.naveenapps.expensemanager.core.designsystem.resources.category_utilities
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.PieChartData
import com.naveenapps.expensemanager.core.model.TransactionUiItem
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/*
 * The one way to show a category's name. Built-in categories (with a defaultKey) are shown in the
 * app's language; user-created ones show their stored name exactly as typed. The names are
 * Compose resources here and Android strings in core:common (for code outside Compose: export,
 * notifications, the widget); CategoryNamesParityTest keeps the two copies identical
 * (OpenSpec change move-remaining-designsystem-components-to-common, design D4).
 */

@Composable
fun Category.displayName(): String = categoryName(defaultKey, name)

@Composable
fun TransactionUiItem.categoryDisplayName(): String = categoryName(categoryDefaultKey, categoryName)

@Composable
fun PieChartData.displayName(): String = categoryName(categoryDefaultKey, name)

@Composable
fun categoryName(defaultKey: String?, name: String): String = defaultCategoryTitle(defaultKey)?.let { stringResource(it) } ?: name

/** [categoryName] outside Compose (iOS's notifications), in the app's current language. */
suspend fun categoryNameText(defaultKey: String?, name: String): String = defaultCategoryTitle(defaultKey)?.let { getString(it) } ?: name

/** The keys of the built-in categories ([defaultCategoryTitle]). */
private val DEFAULT_CATEGORY_KEYS = listOf(
    "clothing", "entertainment", "food", "health", "leisure", "shopping", "transportation", "utilities", "salary", "gift", "coupons",
)

/** Every built-in category's name in the app's language, by key (iOS exports read them at once). */
suspend fun defaultCategoryNames(): Map<String, String> = DEFAULT_CATEGORY_KEYS.associateWith { key ->
    categoryNameText(key, key)
}

/** Same keys as core:common's `defaultCategoryTitleRes`; null for user-created categories and unknown keys. */
private fun defaultCategoryTitle(defaultKey: String?): StringResource? = when (defaultKey) {
    "clothing" -> Res.string.category_clothing
    "entertainment" -> Res.string.category_entertainment
    "food" -> Res.string.category_food
    "health" -> Res.string.category_health
    "leisure" -> Res.string.category_leisure
    "shopping" -> Res.string.category_shopping
    "transportation" -> Res.string.category_transportation
    "utilities" -> Res.string.category_utilities
    "salary" -> Res.string.category_salary
    "gift" -> Res.string.category_gift
    "coupons" -> Res.string.category_coupons
    else -> null
}
