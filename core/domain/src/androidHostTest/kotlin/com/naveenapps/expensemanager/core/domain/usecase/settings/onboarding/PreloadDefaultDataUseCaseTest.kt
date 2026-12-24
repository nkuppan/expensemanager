package com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.category.AddCategoryUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.Currency
import com.naveenapps.expensemanager.core.model.Resource
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PreloadDefaultDataUseCaseTest {

    private val getPreloadStatusUseCase: GetPreloadStatusUseCase = mock()
    private val setPreloadStatusUseCase: SetPreloadStatusUseCase = mock()
    private val addCategoryUseCase: AddCategoryUseCase = mock()
    private val addAccountUseCase: AddAccountUseCase = mock()

    private val getCurrencyUseCase: GetCurrencyUseCase = mock()

    private val useCase = PreloadDefaultDataUseCase(
        getPreloadStatusUseCase = getPreloadStatusUseCase,
        setPreloadStatusUseCase = setPreloadStatusUseCase,
        addCategoryUseCase = addCategoryUseCase,
        addAccountUseCase = addAccountUseCase,
        getCurrencyUseCase = getCurrencyUseCase,
    )

    @Test
    fun seedsTheDefaultsOnceAndSetsTheFlag() = runTest {
        whenever(getPreloadStatusUseCase.invoke()).thenReturn(false)
        whenever(addCategoryUseCase.invoke(any())).thenReturn(Resource.Success(true))
        whenever(addAccountUseCase.invoke(any())).thenReturn(Resource.Success(true))

        whenever(getCurrencyUseCase.invoke()).thenReturn(flowOf(Currency("€", "Euro", code = "EUR")))

        assertThat(useCase()).isTrue()

        BASE_CATEGORY_LIST.forEach { verify(addCategoryUseCase).invoke(it) }
        BASE_ACCOUNT_LIST.forEach { verify(addAccountUseCase).invoke(it.copy(currencyCode = "EUR")) }
        verify(setPreloadStatusUseCase).invoke(true)
    }

    @Test
    fun doesNothingWhenAlreadyPreloaded() = runTest {
        whenever(getPreloadStatusUseCase.invoke()).thenReturn(true)

        assertThat(useCase()).isFalse()

        verify(addCategoryUseCase, never()).invoke(any())
        verify(addAccountUseCase, never()).invoke(any())
        verify(setPreloadStatusUseCase, never()).invoke(any())
    }

    @Test
    fun defaultDataIsUnchanged() {
        assertThat(BASE_CATEGORY_LIST.map { it.id }).containsExactly("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11").inOrder()
        assertThat(BASE_CATEGORY_LIST.map { it.defaultKey }.all { it != null }).isTrue()
        assertThat(BASE_ACCOUNT_LIST.map { Triple(it.id, it.name, it.type) }).containsExactly(
            Triple("1", "Cash", AccountType.REGULAR),
            Triple("2", "Card-xxx", AccountType.CREDIT),
            Triple("3", "Bank Account", AccountType.REGULAR),
        ).inOrder()
    }
}
