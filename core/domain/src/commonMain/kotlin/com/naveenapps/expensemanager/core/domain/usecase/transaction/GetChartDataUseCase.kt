package com.naveenapps.expensemanager.core.domain.usecase.transaction

import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.FormatAmountInCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currencyapi.ConvertAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.filter.daterange.GetTransactionGroupTypeUseCase
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.DateRangeType
import com.naveenapps.expensemanager.core.model.GroupType
import com.naveenapps.expensemanager.core.model.TransactionUiItem
import com.naveenapps.expensemanager.core.model.isExpense
import com.naveenapps.expensemanager.core.model.isIncome
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class GetChartDataUseCase(
    private val getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val getDateRangeUseCase: GetDateRangeUseCase,
    private val getTransactionGroupTypeUseCase: GetTransactionGroupTypeUseCase,
    private val getTransactionWithFilterUseCase: GetTransactionWithFilterUseCase,
    private val convertAmountUseCase: ConvertAmountUseCase,
    private val formatAmountInCurrencyUseCase: FormatAmountInCurrencyUseCase,
    private val dispatcher: AppCoroutineDispatchers,
) {
    @OptIn(ExperimentalTime::class)
    fun invoke(): Flow<AnalysisData> {
        return combine(
            getDateRangeUseCase.invoke(),
            getCurrencyUseCase.invoke(),
            getTransactionWithFilterUseCase.invoke(),
        ) { dateRangeModel, currency, transactions ->

            if (transactions.isNullOrEmpty()) {
                return@combine AnalysisData(emptyList(), null)
            }

            val isAllTime = dateRangeModel.type == DateRangeType.ALL

            // For "All time", always group by year regardless of the repository's suggestion.
            // ranges[1] is Long.MAX_VALUE for ALL, which would make the while loop iterate
            // from 1970 to year ~292 million. Forcing YEAR and clamping both ends to actual
            // transaction dates keeps the chart point count equal to the number of distinct
            // years in the data — naturally bounded, no hard cap needed.
            val groupType = if (isAllTime) {
                GroupType.YEAR
            } else {
                getTransactionGroupTypeUseCase.invoke(dateRangeModel.type)
            }

            val zeroFormatted = getFormattedAmountUseCase.invoke(0.0, currency)

            // Single pass: aggregate totals per date bucket AND build UI items simultaneously.
            // DoubleArray(2) holds [totalExpense, totalIncome] per bucket — avoids the
            // groupBy() call that previously created a HashMap<String, MutableList<Transaction>>,
            // which doubled peak memory by keeping a second reference-structure over all
            // transactions alive alongside the original list.
            val bucketTotals = HashMap<LocalDate, DoubleArray>(minOf(transactions.size, MAX_CHART_POINTS))
            val transactionItems = ArrayList<TransactionUiItem>(transactions.size)

            // If any amount can't be converted, no chart is drawn: a chart missing some
            // transactions would look complete while being wrong.
            var chartAvailable = true
            transactions.forEach { item ->
                val key = chartBucketStart(groupType, item.createdOn)
                val bucket = bucketTotals.getOrPut(key) { DoubleArray(2) }
                val amount = convertAmountUseCase(
                    amount = item.amount.amount,
                    fromCode = item.fromCurrencyCode,
                    toCode = currency.code,
                )
                if (amount == null) {
                    chartAvailable = false
                } else {
                    when {
                        item.category.type.isExpense() -> bucket[0] += amount
                        item.category.type.isIncome() -> bucket[1] += amount
                    }
                }
                // Each row shows what was actually recorded, in its own currency.
                transactionItems.add(
                    item.toTransactionUIModel(
                        formatAmountInCurrencyUseCase(item.amount.amount, item.fromCurrencyCode),
                    ),
                )
            }

            val ranges = dateRangeModel.dateRanges
            val earliestTransactionMs = transactions.minOf { it.createdOn.toEpochMilliseconds() }
            val latestTransactionMs = transactions.maxOf { it.createdOn.toEpochMilliseconds() }

            // For ALL: extend one year before the earliest transaction and one year after
            // the latest, so the chart shows an empty bucket on each side for visual context.
            // For other ranges: clamp only the start (keeps empty trailing buckets visible
            // for ranges the user explicitly selected).
            val effectiveFromMs = if (isAllTime) {
                kotlin.time.Instant.fromEpochMilliseconds(earliestTransactionMs)
                    .minus(1, DateTimeUnit.YEAR, TimeZone.UTC)
                    .toEpochMilliseconds()
            } else {
                maxOf(ranges[0], earliestTransactionMs)
            }
            val effectiveToMs = if (isAllTime) {
                kotlin.time.Instant.fromEpochMilliseconds(latestTransactionMs)
                    .plus(1, DateTimeUnit.YEAR, TimeZone.UTC)
                    .toEpochMilliseconds()
            } else {
                ranges[1]
            }

            var fromDate = kotlin.time.Instant.fromEpochMilliseconds(effectiveFromMs)
            val toDate = kotlin.time.Instant.fromEpochMilliseconds(effectiveToMs)

            val dates = ArrayList<LocalDate>()
            val expenses = ArrayList<FloatEntryModel>()
            val incomes = ArrayList<FloatEntryModel>()
            var index = 0

            // MAX_CHART_POINTS is a safety net for wide CUSTOM ranges (e.g. a custom daily
            // range spanning several years). For DateRangeType.ALL this cap is never hit
            // because the loop is bounded by actual transaction years above.
            while (fromDate <= toDate && index < MAX_CHART_POINTS) {
                val key = chartBucketStart(groupType, fromDate)
                val totals = bucketTotals[key]
                val totalExpense = totals?.get(0) ?: 0.0
                val totalIncome = totals?.get(1) ?: 0.0

                dates.add(key)
                expenses.add(
                    FloatEntryModel(
                        index,
                        totalExpense,
                        if (totalExpense == 0.0) {
                            zeroFormatted
                        } else {
                            getFormattedAmountUseCase.invoke(totalExpense, currency)
                        },
                    ),
                )
                incomes.add(
                    FloatEntryModel(
                        index,
                        totalIncome,
                        if (totalIncome == 0.0) {
                            zeroFormatted
                        } else {
                            getFormattedAmountUseCase.invoke(totalIncome, currency)
                        },
                    ),
                )

                fromDate = getAdjustedDateTime(groupType, fromDate)
                index++
            }

            AnalysisData(
                transactionItems,
                if (bucketTotals.isEmpty() || !chartAvailable) {
                    null
                } else {
                    AnalysisChartData(listOf(expenses, incomes), dates, groupType)
                },
            )
        }.flowOn(dispatcher.computation)
    }

    @OptIn(ExperimentalTime::class)
    private fun getAdjustedDateTime(
        groupType: GroupType,
        fromDate: kotlin.time.Instant,
    ) = when (groupType) {
        GroupType.YEAR -> fromDate.plus(1, DateTimeUnit.YEAR, TimeZone.UTC)
        GroupType.MONTH -> fromDate.plus(1, DateTimeUnit.MONTH, TimeZone.UTC)
        GroupType.DATE -> fromDate.plus(1, DateTimeUnit.DAY, TimeZone.UTC)
    }

    companion object {
        // Caps the chart series length. A daily chart over 500 days is already hard to
        // read on mobile; this also prevents the while loop from allocating unboundedly
        // when the date range is very wide (e.g. DateRangeType.ALL).
        private const val MAX_CHART_POINTS = 500
    }
}

data class FloatEntryModel(
    val index: Int,
    val total: Double,
    val amountString: Amount,
)

data class AnalysisData(
    val transactions: List<TransactionUiItem>,
    val chartData: AnalysisChartData? = null,
)

/**
 * The chart's series. [dates] holds the first day of each bucket (see [chartBucketStart]); the
 * platform UI turns them into labels for [groupType] (year, month name, or day).
 */
data class AnalysisChartData(
    val chartData: List<List<FloatEntryModel>>,
    val dates: List<LocalDate>,
    val groupType: GroupType,
    val title: String? = null,
)

/**
 * The bucket [at] falls in, as the bucket's first day in [zone]: 1 January for [GroupType.YEAR],
 * the 1st of the month for [GroupType.MONTH], the day itself for [GroupType.DATE]. Buckets are
 * keyed by date rather than by display text, so they don't depend on the app's language.
 */
fun chartBucketStart(
    groupType: GroupType,
    at: kotlin.time.Instant,
    zone: TimeZone = TimeZone.currentSystemDefault(),
): LocalDate {
    val date = at.toLocalDateIn(zone)
    return when (groupType) {
        GroupType.YEAR -> LocalDate(date.year, 1, 1)
        GroupType.MONTH -> LocalDate(date.year, date.month, 1)
        GroupType.DATE -> date
    }
}
