package com.naveenapps.expensemanager.feature.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.settings.export.ExportFileUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeUseCase
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.ExportFileType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import com.naveenapps.expensemanager.feature.filter.dateRangeDescription
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExportViewModel(
    getDateRangeUseCase: GetDateRangeUseCase,
    private val exportFileUseCase: ExportFileUseCase,
    private val appComposeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _event = Channel<ExportEvent>()
    val event = _event.receiveAsFlow()

    private val _state = MutableStateFlow(
        ExportState(
            isLoading = true,
            selectedDateRange = DateRangeType.TODAY,
            selectedDateRangeDescription = "",
            fileType = ExportFileType.CSV,
            isAllAccountSelected = true,
            selectedAccounts = emptyList(),
            showAccountSelection = false,
        ),
    )
    val state = _state.asStateFlow()

    init {
        getDateRangeUseCase.invoke().map { dateRange ->
            val description = dateRangeDescription(dateRange)
            _state.update {
                it.copy(
                    selectedDateRange = dateRange.type,
                    selectedDateRangeDescription = description,
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun setExportFileType(exportFileType: ExportFileType) {
        _state.update {
            it.copy(fileType = exportFileType)
        }
    }

    private fun setAccounts(selectedAccounts: List<AccountUiModel>, isAllSelected: Boolean) {
        _state.update {
            it.copy(
                selectedAccounts = selectedAccounts,
                isAllAccountSelected = isAllSelected,
                showAccountSelection = false,
            )
        }
    }

    fun export(uri: String?) {
        viewModelScope.launch {
            val response = exportFileUseCase.invoke(
                _state.value.fileType,
                uri,
                _state.value.selectedDateRange,
                _state.value.selectedAccounts,
                _state.value.isAllAccountSelected,
            )
            when (response) {
                is Resource.Error -> {
                    analyticsRepository.logFailure(
                        "export_${_state.value.fileType.name.lowercase()}",
                        response.exception,
                    )
                    _event.send(ExportEvent.Error)
                }

                is Resource.Success -> {
                    analyticsRepository.logEvent(
                        AnalyticsEvents.EXPORT_DONE,
                        mapOf(AnalyticsParams.FILE_TYPE to _state.value.fileType.name.lowercase()),
                    )
                    _event.send(
                        ExportEvent.FileExported(exportData = response.data),
                    )
                }
            }
        }
    }

    private fun closePage() {
        appComposeNavigator.popBackStack()
    }

    fun processAction(action: ExportAction) {
        when (action) {
            ExportAction.ClosePage -> closePage()

            is ExportAction.StartExport -> {
                export(action.uri)
            }

            ExportAction.CloseAccountSelection -> {
                _state.update { it.copy(showAccountSelection = false) }
            }

            ExportAction.OpenAccountSelection -> {
                _state.update { it.copy(showAccountSelection = true) }
            }

            is ExportAction.ChangeFileType -> {
                setExportFileType(action.fileType)
            }

            is ExportAction.AccountSelection -> {
                setAccounts(
                    selectedAccounts = action.accounts,
                    isAllSelected = action.isAllAccountSelected,
                )
            }
        }
    }
}
