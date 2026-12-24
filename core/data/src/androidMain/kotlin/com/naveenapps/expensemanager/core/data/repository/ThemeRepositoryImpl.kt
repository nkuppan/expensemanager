package com.naveenapps.expensemanager.core.data.repository

import androidx.appcompat.app.AppCompatDelegate
import com.naveenapps.expensemanager.core.datastore.ThemeDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.core.repository.ThemeRepository
import com.naveenapps.expensemanager.core.repository.VersionCheckerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

val defaultTheme = Theme(ThemeMode.SYSTEM)

class ThemeRepositoryImpl(
    private val dataStore: ThemeDataStore,
    private val versionCheckerRepository: VersionCheckerRepository,
    private val dispatchers: AppCoroutineDispatchers,
) : ThemeRepository {

    private fun getDefaultTheme(): Theme = defaultTheme

    override suspend fun saveTheme(theme: Theme): Boolean = withContext(dispatchers.main) {
        // AppCompat's MODE_NIGHT_* constants are the stored values (ThemeMode.storedValue).
        val mode = theme.mode.storedValue
        AppCompatDelegate.setDefaultNightMode(mode)
        withContext(dispatchers.io) {
            dataStore.setTheme(mode)
        }
        true
    }

    override suspend fun applyTheme() = withContext(dispatchers.io) {
        // Re-apply whatever the user last saved (or the system-default fallback if they never
        // picked one) on process start. This used to be hardcoded to MODE_NIGHT_YES, which
        // forced dark mode on every app launch regardless of the user's actual preference.
        val defaultMode = getDefaultTheme().mode.storedValue
        val mode = dataStore.getTheme(defaultMode).first()
        withContext(dispatchers.main) {
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }

    override fun getSelectedTheme(): Flow<Theme> {
        val defaultTheme = getDefaultTheme()
        val defaultMode = defaultTheme.mode.storedValue
        val themes = getThemes()
        return dataStore.getTheme(defaultMode).map { mode ->
            themes.find { theme -> theme.mode.storedValue == mode } ?: defaultTheme
        }
    }

    override fun getThemes(): List<Theme> = when {
        versionCheckerRepository.isAndroidQAndAbove() -> listOf(
            Theme(ThemeMode.LIGHT),
            Theme(ThemeMode.DARK),
            Theme(ThemeMode.BATTERY_SAVER),
            Theme(ThemeMode.SYSTEM),
        )

        else -> listOf(
            Theme(ThemeMode.LIGHT),
            Theme(ThemeMode.DARK),
            Theme(ThemeMode.SYSTEM),
        )
    }
}
