package com.naveenapps.expensemanager.feature.tag

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.tag.CreateTagUseCase
import com.naveenapps.expensemanager.core.domain.usecase.tag.DeleteTagUseCase
import com.naveenapps.expensemanager.core.domain.usecase.tag.GetTagUsageUseCase
import com.naveenapps.expensemanager.core.domain.usecase.tag.RenameTagUseCase
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.model.TagUsage
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class TagListViewModelTest : BaseCoroutineTest() {

    private val getTagUsageUseCase: GetTagUsageUseCase = mock()
    private val createTagUseCase: CreateTagUseCase = mock()
    private val renameTagUseCase: RenameTagUseCase = mock()
    private val deleteTagUseCase: DeleteTagUseCase = mock()
    private val appComposeNavigator: AppComposeNavigator = mock()
    private val analyticsRepository: AnalyticsRepository = mock()

    private val trip = Tag(id = "trip", name = "Trip", createdOn = Clock.System.now(), updatedOn = Clock.System.now())
    private val office = trip.copy(id = "office", name = "Office")

    private lateinit var viewModel: TagListViewModel

    override fun onCreate() {
        super.onCreate()
        whenever(getTagUsageUseCase.invoke()).thenReturn(flowOf(listOf(TagUsage(office, 0), TagUsage(trip, 3))))
        viewModel = TagListViewModel(
            getTagUsageUseCase = getTagUsageUseCase,
            createTagUseCase = createTagUseCase,
            renameTagUseCase = renameTagUseCase,
            deleteTagUseCase = deleteTagUseCase,
            appComposeNavigator = appComposeNavigator,
            analyticsRepository = analyticsRepository,
        )
    }

    @Test
    fun `a name another tag has cannot be saved`() = runTest {
        advanceUntilIdle()
        viewModel.processAction(TagListAction.AddTag)
        viewModel.processAction(TagListAction.ChangeName("#TRIP"))
        viewModel.processAction(TagListAction.SaveTag)
        advanceUntilIdle()

        val editor = viewModel.state.value.editor
        assertThat(editor?.isNameTaken).isTrue()
        assertThat(editor?.canSave).isFalse()
        verify(createTagUseCase, never()).invoke(any())
    }

    @Test
    fun `renaming keeps its own name available and closes the sheet`() = runTest {
        whenever(renameTagUseCase.invoke("trip", "TRIP")).thenReturn(Resource.Success(true))
        advanceUntilIdle()

        viewModel.processAction(TagListAction.RenameTag(trip))
        viewModel.processAction(TagListAction.ChangeName("TRIP"))
        viewModel.processAction(TagListAction.SaveTag)
        advanceUntilIdle()

        verify(renameTagUseCase).invoke("trip", "TRIP")
        assertThat(viewModel.state.value.editor).isNull()
    }

    @Test
    fun `a tag is deleted only after the confirmation`() = runTest {
        whenever(deleteTagUseCase.invoke("trip")).thenReturn(Resource.Success(true))

        viewModel.processAction(TagListAction.AskDelete(trip))
        advanceUntilIdle()
        verify(deleteTagUseCase, never()).invoke(any())

        viewModel.processAction(TagListAction.ConfirmDelete)
        advanceUntilIdle()
        verify(deleteTagUseCase).invoke("trip")
        assertThat(viewModel.state.value.deleting).isNull()
    }
}
