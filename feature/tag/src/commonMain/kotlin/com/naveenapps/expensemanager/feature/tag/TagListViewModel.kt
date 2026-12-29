package com.naveenapps.expensemanager.feature.tag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveenapps.expensemanager.core.domain.usecase.tag.CreateTagUseCase
import com.naveenapps.expensemanager.core.domain.usecase.tag.DeleteTagUseCase
import com.naveenapps.expensemanager.core.domain.usecase.tag.GetTagUsageUseCase
import com.naveenapps.expensemanager.core.domain.usecase.tag.RenameTagUseCase
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.toTagName
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logFailure
import com.naveenapps.expensemanager.feature.tag.resources.Res
import com.naveenapps.expensemanager.feature.tag.resources.error_delete_failed
import com.naveenapps.expensemanager.feature.tag.resources.error_save_failed
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Settings → Tags: every tag with its number of transactions; add, rename and delete. */
class TagListViewModel(
    getTagUsageUseCase: GetTagUsageUseCase,
    private val createTagUseCase: CreateTagUseCase,
    private val renameTagUseCase: RenameTagUseCase,
    private val deleteTagUseCase: DeleteTagUseCase,
    private val appComposeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(TagListState())
    val state = _state.asStateFlow()

    private val _event = Channel<TagListEvent>()
    val event = _event.receiveAsFlow()

    init {
        getTagUsageUseCase.invoke().onEach { tags ->
            _state.update { it.copy(tags = tags, isLoading = false) }
        }.launchIn(viewModelScope)
    }

    private fun changeName(name: String) {
        _state.update { current ->
            val editor = current.editor ?: return@update current
            val tagName = name.toTagName()
            val isTaken = current.tags.any {
                it.tag.id != editor.tag?.id && it.tag.name.equals(tagName, ignoreCase = true)
            }
            current.copy(
                editor = editor.copy(
                    name = name,
                    isNameTaken = isTaken,
                    canSave = tagName.isNotEmpty() && !isTaken,
                ),
            )
        }
    }

    private fun saveTag() {
        val editor = _state.value.editor?.takeIf { it.canSave } ?: return
        // Closed first, so a second tap can't save twice.
        _state.update { it.copy(editor = null) }
        viewModelScope.launch {
            val tag = editor.tag
            val result = if (tag == null) createTagUseCase.invoke(editor.name) else renameTagUseCase.invoke(tag.id, editor.name)
            when (result) {
                is Resource.Success -> if (tag == null) {
                    analyticsRepository.logEvent(
                        AnalyticsEvents.TAG_CREATED,
                        mapOf(AnalyticsParams.SOURCE to SOURCE_TAGS_PAGE),
                    )
                } else {
                    analyticsRepository.logEvent(AnalyticsEvents.TAG_RENAMED, emptyMap())
                }

                is Resource.Error -> {
                    analyticsRepository.logFailure(FAILED_SAVE, result.exception)
                    _event.send(TagListEvent.ShowMessage(Res.string.error_save_failed))
                }
            }
        }
    }

    private fun deleteTag(tag: Tag) {
        _state.update { it.copy(deleting = null) }
        viewModelScope.launch {
            when (val result = deleteTagUseCase.invoke(tag.id)) {
                is Resource.Success -> analyticsRepository.logEvent(AnalyticsEvents.TAG_DELETED, emptyMap())

                is Resource.Error -> {
                    analyticsRepository.logFailure(FAILED_DELETE, result.exception)
                    _event.send(TagListEvent.ShowMessage(Res.string.error_delete_failed))
                }
            }
        }
    }

    fun processAction(action: TagListAction) {
        when (action) {
            TagListAction.ClosePage -> appComposeNavigator.popBackStack()

            TagListAction.AddTag -> _state.update { it.copy(editor = TagEditor()) }

            is TagListAction.RenameTag -> _state.update {
                it.copy(editor = TagEditor(tag = action.tag, name = action.tag.name, canSave = true))
            }

            is TagListAction.ChangeName -> changeName(action.name)

            TagListAction.SaveTag -> saveTag()

            TagListAction.DismissEditor -> _state.update { it.copy(editor = null) }

            is TagListAction.AskDelete -> _state.update { it.copy(deleting = action.tag) }

            TagListAction.ConfirmDelete -> _state.value.deleting?.let(::deleteTag)

            TagListAction.DismissDelete -> _state.update { it.copy(deleting = null) }
        }
    }

    private companion object {
        const val SOURCE_TAGS_PAGE = "tags_page"
        const val FAILED_SAVE = "tag_save"
        const val FAILED_DELETE = "tag_delete"
    }
}
