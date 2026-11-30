package com.naveenapps.expensemanager.core.domain.usecase.settings.filter.amount

import com.naveenapps.expensemanager.core.model.AmountRange
import com.naveenapps.expensemanager.core.repository.TransactionListFilterRepository
import kotlinx.coroutines.flow.Flow

/** The transaction list's saved amount range. */
class GetTransactionListAmountRangeUseCase(
    private val transactionListFilterRepository: TransactionListFilterRepository,
) {

    operator fun invoke(): Flow<AmountRange> = transactionListFilterRepository.getAmountRange()
}
