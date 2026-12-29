package com.naveenapps.expensemanager.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.locale.GetCurrentLocaleUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.DemoDataRepository
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.repository.logSettingChanged
import com.naveenapps.expensemanager.core.settings.domain.repository.DateTimeFormatSettingRepository
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.demo_data_failed
import com.naveenapps.expensemanager.feature.settings.resources.demo_data_loaded
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    getDefaultCurrencyUseCase: GetDefaultCurrencyUseCase,
    getCurrencyUseCase: GetCurrencyUseCase,
    getCurrentThemeUseCase: GetCurrentThemeUseCase,
    getCurrentLocaleUseCase: GetCurrentLocaleUseCase,
    private val settingsRepository: SettingsRepository,
    private val dateTimeFormatSettingRepository: DateTimeFormatSettingRepository,
    private val appComposeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
    /** Null in release builds, which hides the debug-only "Load demo data" option. */
    private val demoDataRepository: DemoDataRepository? = null,
) : ViewModel() {

    private val _event = Channel<SettingEvent>()
    val event = _event.receiveAsFlow()

    private val _state = MutableStateFlow(
        SettingState(
            currency = getDefaultCurrencyUseCase.invoke(),
            theme = null,
            showThemeSelection = false,
            isDemoDataAvailable = demoDataRepository != null,
        ),
    )
    val state = _state.asStateFlow()

    init {
        getCurrencyUseCase.invoke().onEach { currency ->
            _state.update { it.copy(currency = currency) }
        }.launchIn(viewModelScope)

        getCurrentThemeUseCase.invoke().onEach { theme ->
            _state.update { it.copy(theme = theme) }
        }.launchIn(viewModelScope)

        getCurrentLocaleUseCase.invoke().onEach { locale ->
            _state.update { it.copy(locale = locale) }
        }.launchIn(viewModelScope)

        dateTimeFormatSettingRepository.getDateTimeFormat().onEach { format ->
            _state.update { it.copy(dateFormat = format.date, timeFormat = format.time) }
        }.launchIn(viewModelScope)

        // Security section
        settingsRepository.isAppLockEnabled().onEach { enabled ->
            _state.update { it.copy(isAppLockEnabled = enabled) }
        }.launchIn(viewModelScope)

        settingsRepository.isScreenshotBlocked().onEach { blocked ->
            _state.update { it.copy(isScreenshotBlocked = blocked) }
        }.launchIn(viewModelScope)
    }

    private fun openCurrencyCustomiseScreen() {
        appComposeNavigator.navigate(ExpenseManagerScreens.CurrencyCustomiseScreen)
    }

    private fun openExportScreen() {
        appComposeNavigator.navigate(ExpenseManagerScreens.ExportScreen)
    }

    private fun openNotificationScreen() {
        appComposeNavigator.navigate(ExpenseManagerScreens.ReminderScreen)
    }

    private fun closePage() {
        appComposeNavigator.popBackStack()
    }

    private fun openAboutUs() {
        appComposeNavigator.navigate(ExpenseManagerScreens.AboutUsScreen)
    }

    private fun openAdvancedSettings() {
        appComposeNavigator.navigate(ExpenseManagerScreens.AdvancedSettingsScreen)
    }

    private fun loadDemoData() {
        val repository = demoDataRepository ?: return
        _state.update { it.copy(showDemoDataConfirmation = false, isDemoDataLoading = true) }
        viewModelScope.launch {
            val result = repository.loadDemoData()
            _state.update { it.copy(isDemoDataLoading = false) }
            _event.send(
                SettingEvent.ShowMessage(
                    if (result.isSuccess) Res.string.demo_data_loaded else Res.string.demo_data_failed,
                ),
            )
        }
    }

    fun processAction(action: SettingAction) {
        when (action) {
            SettingAction.LoadDemoData -> _state.update { it.copy(showDemoDataConfirmation = true) }

            SettingAction.ConfirmDemoData -> loadDemoData()

            SettingAction.DismissDemoData -> _state.update { it.copy(showDemoDataConfirmation = false) }

            SettingAction.ClosePage -> closePage()

            SettingAction.OpenAboutUs -> openAboutUs()

            SettingAction.OpenAdvancedSettings -> openAdvancedSettings()

            SettingAction.OpenCurrencyEdit -> openCurrencyCustomiseScreen()

            SettingAction.OpenExport -> openExportScreen()

            SettingAction.OpenRecurringTransactions ->
                appComposeNavigator.navigate(ExpenseManagerScreens.RecurringTransactions)

            SettingAction.OpenDebts -> appComposeNavigator.navigate(ExpenseManagerScreens.DebtList)

            SettingAction.OpenTags -> appComposeNavigator.navigate(ExpenseManagerScreens.TagList)

            SettingAction.OpenBackup -> appComposeNavigator.navigate(ExpenseManagerScreens.AutoBackupScreen)

            SettingAction.OpenNotification -> openNotificationScreen()

            SettingAction.ShareApp -> {
                viewModelScope.launch {
                    analyticsRepository.logEvent(
                        AnalyticsEvents.SHARE_APP,
                        mapOf(AnalyticsParams.SOURCE to SETTINGS_SHARE_MEDIUM),
                    )
                    _event.send(SettingEvent.ShareApp)
                }
            }

            SettingAction.OpenRateUs -> {
                viewModelScope.launch {
                    analyticsRepository.logEvent(AnalyticsEvents.RATE_US_CLICKED, emptyMap())
                    _event.send(SettingEvent.RateUs)
                }
            }

            SettingAction.DismissThemeSelection -> {
                _state.update { it.copy(showThemeSelection = false) }
            }

            SettingAction.ShowThemeSelection -> {
                _state.update { it.copy(showThemeSelection = true) }
            }

            SettingAction.DismissLanguageSelection -> {
                _state.update { it.copy(showLanguageSelection = false) }
            }

            SettingAction.ShowLanguageSelection -> {
                _state.update { it.copy(showLanguageSelection = true) }
            }

            SettingAction.ToggleAppLock -> {
                viewModelScope.launch {
                    val newValue = !_state.value.isAppLockEnabled
                    settingsRepository.setAppLockEnabled(newValue)
                    _state.update { it.copy(isAppLockEnabled = newValue) }
                    analyticsRepository.logSettingChanged("app_lock", newValue.toString())
                }
            }

            is SettingAction.SelectDateFormat -> viewModelScope.launch {
                dateTimeFormatSettingRepository.saveDateFormat(action.format)
                analyticsRepository.logSettingChanged("date_format", action.format.name.lowercase())
            }

            is SettingAction.SelectTimeFormat -> viewModelScope.launch {
                dateTimeFormatSettingRepository.saveTimeFormat(action.format)
                analyticsRepository.logSettingChanged("time_format", action.format.name.lowercase())
            }

            SettingAction.ToggleScreenshotBlock -> {
                viewModelScope.launch {
                    val newValue = !_state.value.isScreenshotBlocked
                    settingsRepository.setScreenshotBlocked(newValue)
                    _state.update { it.copy(isScreenshotBlocked = newValue) }
                    analyticsRepository.logSettingChanged("block_screenshots", newValue.toString())
                }
            }
        }
    }
}

/** The `utm_medium` of the Settings share, as AppShareLink.MEDIUM_SETTINGS. */
internal const val SETTINGS_SHARE_MEDIUM = "settings"
