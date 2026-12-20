package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetPayeeSuggestionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.PayeeSuggestions
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.ai.AiCategorySuggestion
import com.naveenapps.expensemanager.core.model.ai.AiConsentState
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class SuggestCategoryUseCaseTest : BaseCoroutineTest() {

    private val aiRepository: AiRepository = mock()
    private val consentRepository: AiConsentRepository = mock()
    private val getAllCategoryUseCase: GetAllCategoryUseCase = mock()
    private val getPayeeSuggestionsUseCase: GetPayeeSuggestionsUseCase = mock()
    private val analyticsRepository: AnalyticsRepository = mock()

    private val food = category("food", "Food")
    private val rent = category("rent", "Rent")

    private fun category(id: String, name: String) = Category(
        id = id,
        name = name,
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(name = "ic_category", backgroundColor = "#000000"),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
    )

    private fun useCase() = SuggestCategoryUseCase(
        aiRepository,
        consentRepository,
        getAllCategoryUseCase,
        getPayeeSuggestionsUseCase,
        analyticsRepository,
    )

    private fun arrange(consent: Boolean, localIds: List<String> = emptyList()) {
        whenever(getAllCategoryUseCase.invoke()).thenReturn(flowOf(listOf(food, rent)))
        whenever(consentRepository.consentState()).thenReturn(
            flowOf(AiConsentState(granted = consent, version = AiConsentState.CURRENT_CONSENT_VERSION)),
        )
        runBlocking {
            whenever(getPayeeSuggestionsUseCase.invoke(any(), anyOrNull())).thenReturn(PayeeSuggestions(localIds))
        }
    }

    @Test
    fun `without consent no request is sent and local suggestions survive`() = runTest {
        arrange(consent = false, localIds = listOf("rent"))

        val result = useCase()(TransactionType.EXPENSE, "Landlord")

        assertThat(result.categories.map { it.id }).containsExactly("rent")
        assertThat(result.needsConsent).isTrue()
        verify(aiRepository, never()).suggestCategory(any())
    }

    @Test
    fun `AI ids are resolved to local categories and deduplicated`() = runTest {
        arrange(consent = true, localIds = listOf("rent"))
        whenever(aiRepository.suggestCategory(any())).thenReturn(
            Resource.Success(listOf(AiCategorySuggestion("food", 0.9f), AiCategorySuggestion("unknown", 0.8f))),
        )

        val result = useCase()(TransactionType.EXPENSE, "Groceries")

        assertThat(result.categories.map { it.id }).containsExactly("food", "rent").inOrder()
        assertThat(result.source).isEqualTo(SuggestionSource.MIXED)
    }

    @Test
    fun `offline failures fall back to the local heuristic`() = runTest {
        arrange(consent = true, localIds = listOf("rent"))
        whenever(aiRepository.suggestCategory(any())).thenReturn(
            Resource.Error(AiException(AiFailureReason.OFFLINE)),
        )

        val result = useCase()(TransactionType.EXPENSE, "Landlord")

        assertThat(result.categories.map { it.id }).containsExactly("rent")
        assertThat(result.source).isEqualTo(SuggestionSource.LOCAL)
        assertThat(result.failureReason).isEqualTo(AiFailureReason.OFFLINE)
    }

    @Test
    fun `transfers never transmit a note`() = runTest {
        arrange(consent = true)

        useCase()(TransactionType.TRANSFER, "Rent")

        verify(aiRepository, never()).suggestCategory(any())
    }
}
