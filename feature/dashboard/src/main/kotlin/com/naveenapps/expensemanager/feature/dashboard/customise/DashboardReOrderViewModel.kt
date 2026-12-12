package com.naveenapps.expensemanager.feature.dashboard.customise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.designsystem.components.swap
import com.naveenapps.expensemanager.core.model.DashboardSection
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardReOrderState(
    val sections: List<DashboardSection> = emptyList(),
    /** Sections the user hid from Home; they keep their place in [sections]. */
    val hidden: Set<DashboardSection> = emptySet(),
    /** True once the order or the hidden sections differ from what's saved. */
    val showSaveButton: Boolean = false,
)

sealed class DashboardReOrderAction {
    data object ClosePage : DashboardReOrderAction()

    data object Save : DashboardReOrderAction()

    /** Back to the default order with every section shown (still needs Save, like any other change). */
    data object Reset : DashboardReOrderAction()

    data class Swap(val fromIndex: Int, val toIndex: Int) : DashboardReOrderAction()

    /** Hide a shown section from Home, or show a hidden one again. */
    data class ToggleHidden(val section: DashboardSection) : DashboardReOrderAction()
}

/**
 * Customise dashboard: same drag-to-reorder flow as Accounts → Re-order, plus hiding sections
 * from Home, then Save.
 */
class DashboardReOrderViewModel(
    private val settingsRepository: SettingsRepository,
    private val appComposeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardReOrderState())
    val state = _state.asStateFlow()

    private var savedOrder: List<DashboardSection> = DashboardSection.DEFAULT_ORDER
    private var savedHidden: Set<DashboardSection> = emptySet()

    init {
        // Read once: a later emission must not undo a drag in progress.
        viewModelScope.launch {
            savedOrder = settingsRepository.getDashboardOrder().first()
            savedHidden = settingsRepository.getDashboardHiddenSections().first()
            _state.update { it.copy(sections = savedOrder, hidden = savedHidden, showSaveButton = false) }
        }
    }

    private fun update(
        sections: List<DashboardSection> = _state.value.sections,
        hidden: Set<DashboardSection> = _state.value.hidden,
    ) {
        _state.update {
            it.copy(
                sections = sections,
                hidden = hidden,
                showSaveButton = sections != savedOrder || hidden != savedHidden,
            )
        }
    }

    private fun toggleHidden(section: DashboardSection) {
        val hidden = _state.value.hidden
        update(hidden = if (section in hidden) hidden - section else hidden + section)
    }

    private fun save() {
        viewModelScope.launch {
            settingsRepository.setDashboardOrder(_state.value.sections)
            settingsRepository.setDashboardHiddenSections(_state.value.hidden)
            analyticsRepository.logEvent(AnalyticsEvents.DASHBOARD_CUSTOMISED, emptyMap())
            appComposeNavigator.popBackStack()
        }
    }

    fun processAction(action: DashboardReOrderAction) {
        when (action) {
            DashboardReOrderAction.ClosePage -> appComposeNavigator.popBackStack()

            DashboardReOrderAction.Save -> save()

            DashboardReOrderAction.Reset -> update(sections = DashboardSection.DEFAULT_ORDER, hidden = emptySet())

            is DashboardReOrderAction.Swap ->
                update(sections = _state.value.sections.swap(action.fromIndex, action.toIndex))

            is DashboardReOrderAction.ToggleHidden -> toggleHidden(action.section)
        }
    }
}
