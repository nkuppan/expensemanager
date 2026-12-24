package com.naveenapps.expensemanager.feature.settings

import org.jetbrains.compose.resources.StringResource

sealed class SettingEvent {

    data object RateUs : SettingEvent()

    data object ShareApp : SettingEvent()

    data class ShowMessage(val messageResId: StringResource) : SettingEvent()
}
