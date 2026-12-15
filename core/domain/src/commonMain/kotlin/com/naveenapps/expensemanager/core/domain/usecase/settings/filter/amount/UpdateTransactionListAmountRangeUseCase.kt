package com.naveenapps.expensemanager.core.domain.usecase.settings.filter.amount

import com.naveenapps.expensemanager.core.model.AmountRange
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.TransactionListFilterRepository

/**
 * Saves the transaction list's amount range; [AmountRange.NONE] clears it. A minimum above the
 * maximum is refused, since nothing could match it.
 */
class UpdateTransactionListAmountRangeUseCase(
    private val transactionListFilterRepository: TransactionListFilterRepository,
) {

    suspend operator fun invoke(range: AmountRange): Resource<Boolean> = if (range.isValid) {
        transactionListFilterRepository.setAmountRange(range)
    } else {
        Resource.Error(IllegalArgumentException("Minimum amount is above the maximum"))
    }
}
