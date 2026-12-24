package com.naveenapps.expensemanager.feature.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetThemesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.SaveThemeUseCase
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logSettingChanged
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class ThemeViewModel(
    getSelectedTheme: GetCurrentThemeUseCase,
    getThemesUseCase: GetThemesUseCase,
    private val saveThemeUseCase: SaveThemeUseCase,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _currentTheme = MutableStateFlow(
        Theme(ThemeMode.SYSTEM),
    )
    val currentTheme = _currentTheme.asStateFlow()

    private val _themes = MutableStateFlow<List<Theme>>(emptyList())
    val themes = _themes.asStateFlow()

    init {
        getSelectedTheme.invoke().onEach {
            _currentTheme.value = it
        }.launchIn(viewModelScope)

        _themes.value = getThemesUseCase.invoke()
    }

    fun setTheme(theme: Theme?) {
        theme ?: return
        viewModelScope.launch {
            saveThemeUseCase.invoke(theme)
            analyticsRepository.logSettingChanged(
                "theme",
                when (theme.mode) {
                    ThemeMode.LIGHT -> "light"
                    ThemeMode.DARK -> "dark"
                    ThemeMode.BATTERY_SAVER -> "battery"
                    ThemeMode.SYSTEM -> "system"
                },
            )
        }
    }
}
