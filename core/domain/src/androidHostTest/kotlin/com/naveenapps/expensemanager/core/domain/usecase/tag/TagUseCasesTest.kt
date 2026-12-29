package com.naveenapps.expensemanager.core.domain.usecase.tag

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.settings.filter.tag.GetSelectedTagsUseCase
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import com.naveenapps.expensemanager.core.repository.TagRepository
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class TagUseCasesTest {

    private val tagRepository: TagRepository = mock()
    private val settingsRepository: SettingsRepository = mock()

    private fun tag(id: String) = Tag(
        id = id,
        name = id,
        createdOn = Instant.fromEpochMilliseconds(0),
        updatedOn = Instant.fromEpochMilliseconds(0),
    )

    @Test
    fun `a new tag gets its cleaned name and an id`() = runTest {
        whenever(tagRepository.addTag(any())).thenReturn(Resource.Success(tag("saved")))

        CreateTagUseCase(tagRepository).invoke("  #Goa  trip ")

        val saved = argumentCaptor<Tag>()
        verify(tagRepository).addTag(saved.capture())
        assertThat(saved.firstValue.name).isEqualTo("Goa trip")
        assertThat(saved.firstValue.id).isNotEmpty()
    }

    @Test
    fun `a blank name is refused`() = runTest {
        assertThat(CreateTagUseCase(tagRepository).invoke(" # ")).isInstanceOf(Resource.Error::class.java)
        assertThat(RenameTagUseCase(tagRepository).invoke("trip", "  ")).isInstanceOf(Resource.Error::class.java)

        verify(tagRepository, never()).addTag(any())
        verify(tagRepository, never()).renameTag(any(), any())
    }

    @Test
    fun `a deleted tag drops out of the filter`() = runTest {
        val tags = MutableStateFlow(listOf(tag("office"), tag("trip")))
        whenever(settingsRepository.getTags()).thenReturn(flowOf(listOf("trip")))
        whenever(tagRepository.getTags()).thenReturn(tags)

        GetSelectedTagsUseCase(settingsRepository, tagRepository).invoke().test {
            assertThat(awaitItem().map { it.id }).containsExactly("trip")

            tags.value = listOf(tag("office"))
            assertThat(awaitItem()).isEmpty()
        }
    }
}
