package com.naveenapps.expensemanager.feature.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmEmptyAction
import com.naveenapps.expensemanager.core.designsystem.em.EmEmptyState
import com.naveenapps.expensemanager.core.designsystem.em.EmSegmented
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.ui.components.PagerIndicator
import com.naveenapps.expensemanager.core.model.BudgetPeriod
import com.naveenapps.expensemanager.feature.budget.components.BudgetGauge
import com.naveenapps.expensemanager.feature.budget.components.BudgetProgress
import com.naveenapps.expensemanager.feature.budget.label
import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.home_budget_create
import com.naveenapps.expensemanager.feature.dashboard.resources.home_budget_none
import com.naveenapps.expensemanager.feature.dashboard.resources.home_budget_page
import com.naveenapps.expensemanager.feature.dashboard.resources.tap_to_set_spending_limit
import org.jetbrains.compose.resources.stringResource

/**
 * Home's budget card: everything in one card. A Monthly / Annual switch at the top, then the
 * budgets for that period as a half-circle gauge (what's left in the middle, spent and limit tiles,
 * and how much can be spent per day for the rest of the period).
 *
 * - One budget: just its gauge, nothing to swipe.
 * - Several (e.g. an overall budget plus category ones): swipe between their gauges inside the
 *   card, largest limit first (see [pickHomeBudgets]), with page dots at the bottom of the card.
 * - None: an offer to create one for that period.
 *
 * Tapping the card opens the budget currently shown. Each period keeps its own page, so switching
 * Monthly / Annual and back returns to the same budget.
 */
@Composable
internal fun HomeBudgetCard(
    budgets: HomeBudgets,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var period by rememberSaveable { mutableStateOf(BudgetPeriod.MONTHLY) }

    // The pagers read their page count through these, so adding or deleting a budget updates them.
    val monthlyCount by rememberUpdatedState(budgets.monthly.size)
    val yearlyCount by rememberUpdatedState(budgets.yearly.size)
    val monthlyPager = rememberPagerState(pageCount = { monthlyCount })
    val yearlyPager = rememberPagerState(pageCount = { yearlyCount })
    fun pagerFor(p: BudgetPeriod) = if (p == BudgetPeriod.MONTHLY) monthlyPager else yearlyPager

    val periodBudgets = if (period == BudgetPeriod.MONTHLY) budgets.monthly else budgets.yearly
    val shownBudget = periodBudgets.getOrNull(pagerFor(period).currentPage.coerceAtMost(periodBudgets.lastIndex))

    EmCard(
        modifier = modifier.fillMaxWidth(),
        onClick = shownBudget?.let { budget -> { onAction(DashboardAction.OpenBudgetDetails(budget.id)) } },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = EmTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmSegmented(
                options = BudgetPeriod.entries,
                selected = period,
                onSelect = { period = it },
                label = { it.label() },
                modifier = Modifier.fillMaxWidth(0.72f),
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.xl))

            AnimatedContent(
                targetState = period to periodBudgets,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                // Animate only when the period or the layout (none / one / several) changes. Adding a
                // third budget to two just adds a page, and a pager's state is never shown twice.
                contentKey = { (shownPeriod, shownBudgets) -> shownPeriod to shownBudgets.size.coerceAtMost(2) },
                label = "home budget",
            ) { (shownPeriod, shownBudgets) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    when (shownBudgets.size) {
                        0 -> NoBudget(
                            periodName = if (shownPeriod == BudgetPeriod.MONTHLY) {
                                monthAndYear(budgets)
                            } else {
                                budgets.year
                            },
                            onCreate = { onAction(DashboardAction.OpenBudgetCreate(shownPeriod)) },
                            modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
                        )

                        1 -> HomeBudgetGauge(budget = shownBudgets.single(), onAction = onAction)

                        else -> HomeBudgetPages(
                            budgets = shownBudgets,
                            pagerState = pagerFor(shownPeriod),
                            onAction = onAction,
                        )
                    }
                }
            }
        }
    }
}

/** Several budgets for one period: swipe between them inside the card; the dots show where you are. */
@Composable
private fun HomeBudgetPages(
    budgets: List<BudgetProgress>,
    pagerState: PagerState,
    onAction: (DashboardAction) -> Unit,
) {
    HorizontalPager(
        state = pagerState,
        // Pages slide edge to edge of the card; each gauge keeps the card's inner padding. Gauges can
        // differ in height (an over-budget one has an extra line), so ease the change.
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        pageSpacing = 16.dp,
        verticalAlignment = Alignment.Top,
        key = { page -> budgets[page].id },
    ) { page ->
        HomeBudgetGauge(budget = budgets[page], onAction = onAction)
    }

    Spacer(modifier = Modifier.height(EmTheme.spacing.lg))

    val currentPage = pagerState.currentPage.coerceIn(0, budgets.lastIndex)
    PagerIndicator(
        pageCount = budgets.size,
        currentPage = currentPage,
        description = stringResource(Res.string.home_budget_page, currentPage + 1, budgets.size),
    )
}

@Composable
private fun HomeBudgetGauge(budget: BudgetProgress, onAction: (DashboardAction) -> Unit) {
    BudgetGauge(
        budget = budget,
        onEdit = { onAction(DashboardAction.EditBudget(budget.id)) },
        modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
    )
}

@Composable
private fun NoBudget(periodName: String, onCreate: () -> Unit, modifier: Modifier = Modifier) {
    EmEmptyState(
        icon = Icons.Outlined.Savings,
        title = stringResource(Res.string.home_budget_none, periodName),
        body = stringResource(Res.string.tap_to_set_spending_limit),
        action = EmEmptyAction(stringResource(Res.string.home_budget_create), onCreate),
        compact = true,
        modifier = modifier,
    )
}

/** "October 2026" for the month being viewed, in the user's language. */
@Composable
private fun monthAndYear(budgets: HomeBudgets): String {
    val month = budgets.month ?: return budgets.year
    return remember(month) { formatMonthYear(month) }
}
