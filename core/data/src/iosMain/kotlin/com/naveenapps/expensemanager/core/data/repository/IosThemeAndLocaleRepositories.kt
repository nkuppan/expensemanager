package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.LocaleDataStore
import com.naveenapps.expensemanager.core.datastore.ThemeDataStore
import com.naveenapps.expensemanager.core.model.AppLocale
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.core.repository.LocaleRepository
import com.naveenapps.expensemanager.core.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

// Theme and language on iOS (OpenSpec change add-ios-theme-and-language).

/**
 * The theme is saved in the same settings file and key as on Android; the shared App() reads it
 * and draws light or dark. There is no Battery saver mode on iOS.
 */
internal class IosThemeRepository(private val dataStore: ThemeDataStore) : ThemeRepository {

    override suspend fun saveTheme(theme: Theme): Boolean {
        dataStore.setTheme(theme.mode.storedValue)
        return true
    }

    // Nothing to re-apply on launch: App() follows getSelectedTheme().
    override suspend fun applyTheme() = Unit

    override fun getSelectedTheme(): Flow<Theme> = dataStore.getTheme(ThemeMode.SYSTEM.storedValue).map { mode ->
        Theme(ThemeMode.fromStored(mode).takeIf { it != ThemeMode.BATTERY_SAVER } ?: ThemeMode.SYSTEM)
    }

    override fun getThemes(): List<Theme> = listOf(
        Theme(ThemeMode.LIGHT),
        Theme(ThemeMode.DARK),
        Theme(ThemeMode.SYSTEM),
    )
}

/**
 * iOS sets an app's language in the system Settings app (per-app language), not at run time: the
 * selected language is the one the app runs in, and choosing one opens the app's Settings page.
 */
internal class IosLocaleRepository(private val dataStore: LocaleDataStore) : LocaleRepository {

    override suspend fun saveLocale(locale: AppLocale): Boolean {
        dataStore.setLocaleTag(locale.tag)
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return false
        UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any>(), null)
        return true
    }

    override suspend fun applyLocale() = Unit

    override fun getSelectedLocale(): Flow<AppLocale> = flowOf(currentLocale())

    override fun getLocales(): List<AppLocale> = APP_LOCALES

    /** The language the app runs in ("pt-BR" matches "pt"); system default if it isn't one of ours. */
    private fun currentLocale(): AppLocale {
        val running = (NSBundle.mainBundle.preferredLocalizations.firstOrNull() as? String).orEmpty()
        val language = running.substringBefore('-').substringBefore('_')
        return APP_LOCALES.firstOrNull { it.tag.isNotEmpty() && it.tag == language } ?: defaultLocale
    }
}
