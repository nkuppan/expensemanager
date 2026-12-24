package com.naveenapps.expensemanager.feature.transaction.search

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import com.naveenapps.expensemanager.core.common.utils.localizedCategoryName
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.repository.LocaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Reads built-in category names in the language picked in Settings → Language. It builds a context
 * for that language instead of using the application context's own: before Android 13, AppCompat's
 * in-app language only reaches activity contexts. A blank tag means "system default".
 */
internal class LocalizedCategoryDisplayNames(
    private val context: Context,
    private val localeRepository: LocaleRepository,
) : CategoryDisplayNames {

    override fun lookup(): Flow<(Category) -> String> = localeRepository.getSelectedLocale().map { locale ->
        val localized = if (locale.tag.isBlank()) {
            context
        } else {
            val configuration = Configuration(context.resources.configuration)
            configuration.setLocales(LocaleList.forLanguageTags(locale.tag))
            context.createConfigurationContext(configuration)
        }
        val displayName: (Category) -> String = { category ->
            localized.localizedCategoryName(category.defaultKey, category.name)
        }
        displayName
    }
}
