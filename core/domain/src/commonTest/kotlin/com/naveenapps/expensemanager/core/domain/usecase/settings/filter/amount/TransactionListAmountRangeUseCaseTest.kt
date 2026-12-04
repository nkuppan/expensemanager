package com.naveenapps.expensemanager.core.domain.usecase.settings.filter.amount

import com.naveenapps.expensemanager.core.model.AmountRange
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.TransactionListFilterRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class TransactionListAmountRangeUseCaseTest {

    private val repository = object : TransactionListFilterRepository {
        val saved = MutableStateFlow(AmountRange.NONE)
        override fun getAmountRange(): Flow<AmountRange> = saved
        override suspend fun setAmountRange(range: AmountRange): Resource<Boolean> {
            saved.value = range
            return Resource.Success(true)
        }
    }
    private val get = GetTransactionListAmountRangeUseCase(repository)
    private val update = UpdateTransactionListAmountRangeUseCase(repository)

    @Test
    fun savesAndClearsTheRange() = runTest {
        assertEquals(AmountRange.NONE, get().first())

        assertIs<Resource.Success<Boolean>>(update(AmountRange(minMilli = 100_000L)))
        assertEquals(AmountRange(minMilli = 100_000L), get().first())

        update(AmountRange.NONE)
        assertEquals(AmountRange.NONE, get().first())
    }

    @Test
    fun refusesAMinimumAboveTheMaximum() = runTest {
        val result = update(AmountRange(minMilli = 500_000L, maxMilli = 100_000L))

        assertIs<Resource.Error>(result)
        assertEquals(AmountRange.NONE, get().first())
    }
}
