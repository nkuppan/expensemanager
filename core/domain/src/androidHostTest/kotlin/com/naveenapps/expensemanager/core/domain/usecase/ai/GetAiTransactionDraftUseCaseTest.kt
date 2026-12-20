package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.ai.AiConsentState
import com.naveenapps.expensemanager.core.model.ai.AiTransactionDraft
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class GetAiTransactionDraftUseCaseTest : BaseCoroutineTest() {

    private val aiRepository: AiRepository = mock()
    private val consentRepository: AiConsentRepository = mock()
    private val getAllCategoryUseCase: GetAllCategoryUseCase = mock()
    private val analyticsRepository: AnalyticsRepository = mock()

    private val clothing = Category(
        id = "2",
        name = "Clothing",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(name = "ic_check", backgroundColor = "#000000"),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "clothing",
    )

    private fun useCase() = GetAiTransactionDraftUseCase(
        aiRepository,
        consentRepository,
        getAllCategoryUseCase,
        analyticsRepository,
    )

    private fun arrange(granted: Boolean = true) {
        whenever(consentRepository.consentState()).thenReturn(
            flowOf(AiConsentState(granted = granted, version = AiConsentState.CURRENT_CONSENT_VERSION)),
        )
        whenever(getAllCategoryUseCase.invoke()).thenReturn(flowOf(listOf(clothing)))
    }

    @Test
    fun `no consent means no transmission`() = runTest {
        arrange(granted = false)

        val result = useCase()("today cloth purchase 30000", "INR")

        assertThat(result.needsConsent).isTrue()
        verify(aiRepository, never()).parseTransaction(any())
    }

    @Test
    fun `draft is validated and resolved to local category`() = runTest {
        arrange()
        runBlocking {
            whenever(aiRepository.parseTransaction(any())).thenReturn(
                Resource.Success(
                    AiTransactionDraft(
                        type = "EXPENSE",
                        amount = 30000.0,
                        categoryKey = "clothing",
                        dayOffset = 0,
                        notes = "cloth purchase",
                    ),
                ),
            )
        }

        val result = useCase()("today cloth purchase 30000", "INR")

        assertThat(result.invalid).isFalse()
        assertThat(result.draft?.amount).isEqualTo(30000.0)
        assertThat(result.draft?.type).isEqualTo(TransactionType.EXPENSE)
        assertThat(result.draft?.category).isEqualTo(clothing)
        assertThat(result.draft?.notes).isEqualTo("cloth purchase")
    }

    @Test
    fun `invalid amounts and unknown types are rejected`() = runTest {
        arrange()
        runBlocking {
            whenever(aiRepository.parseTransaction(any())).thenReturn(
                Resource.Success(AiTransactionDraft(type = "EXPENSE", amount = -5.0)),
            )
        }
        assertThat(useCase()("minus five", "INR").invalid).isTrue()

        runBlocking {
            whenever(aiRepository.parseTransaction(any())).thenReturn(
                Resource.Success(AiTransactionDraft(type = "GIFT", amount = 5.0)),
            )
        }
        assertThat(useCase()("gift five", "INR").invalid).isTrue()
    }

    @Test
    fun `gateway failure is reported without a draft`() = runTest {
        arrange()
        runBlocking {
            whenever(aiRepository.parseTransaction(any())).thenReturn(
                Resource.Error(AiException(AiFailureReason.OFFLINE)),
            )
        }

        val result = useCase()("today cloth 30000", "INR")

        // Gateway failed, but the user still gets a usable draft from the on-device parser.
        assertThat(result.draft?.amount).isEqualTo(30000.0)
        assertThat(result.draft?.category).isEqualTo(clothing)
        assertThat(result.usedLocalFallback).isTrue()
        assertThat(result.failureReason).isNull()
    }

    @Test
    fun `unparseable sentences still report the gateway failure`() = runTest {
        arrange()
        runBlocking {
            whenever(aiRepository.parseTransaction(any())).thenReturn(
                Resource.Error(AiException(AiFailureReason.OFFLINE)),
            )
        }

        val result = useCase()("nothing useful here", "INR")

        assertThat(result.draft).isNull()
        assertThat(result.failureReason).isEqualTo(AiFailureReason.OFFLINE)
    }
}
