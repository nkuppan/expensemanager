package com.naveenapps.expensemanager.feature.settings

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.AppLocale
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.Theme
import com.naveenapps.expensemanager.core.settings.domain.model.DateFormatType
import com.naveenapps.expensemanager.core.settings.domain.model.TimeFormatType

@Stable
data class SettingState(
    val currency: Currency,
    val theme: Theme?,
    val locale: AppLocale? = null,
    val showThemeSelection: Boolean,
    val showLanguageSelection: Boolean = false,
    /** Settings → Date format / Time format. */
    val dateFormat: DateFormatType = DateFormatType.DEFAULT,
    val timeFormat: TimeFormatType = TimeFormatType.DEFAULT,
    // Security section
    val isAppLockEnabled: Boolean = false,
    val isScreenshotBlocked: Boolean = false,
    // Developer section — debug builds only (see DemoDataRepository).
    val isDemoDataAvailable: Boolean = false,
    val showDemoDataConfirmation: Boolean = false,
    val isDemoDataLoading: Boolean = false,
)
