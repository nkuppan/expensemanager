package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmCardVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmIconTile
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.feature.onboarding.resources.Res
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_budget_sample_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_budget_sample_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_daily_sample_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_daily_sample_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_upcoming_sample_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_upcoming_sample_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_weekly_sample_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_notify_weekly_sample_title
import org.jetbrains.compose.resources.stringResource

private const val LOOP_MILLIS = 9_000

/** Where in the loop each example arrives, and how long its arrival takes. */
private const val FIRST_ARRIVAL = 0.03f
private const val ARRIVAL_GAP = 0.17f
private const val ARRIVAL_LENGTH = 0.06f

/**
 * Example notifications arriving one at a time, the newest on top, as on a phone. They are the
 * four kinds the app really sends, with made-up amounts.
 *
 * The cards are measured once and only moved in the layer block, so a running animation causes no
 * recomposition or layout.
 */
@Composable
internal fun NotificationStream(samples: SampleAmounts, modifier: Modifier = Modifier) {
    val progress = rememberLoop(LOOP_MILLIS)
    val gap = EmTheme.spacing.sm

    Layout(
        modifier = modifier.fillMaxWidth(),
        // Oldest first: a later child is drawn over an earlier one.
        content = {
            ExampleNotification(
                icon = Icons.Outlined.Savings,
                title = stringResource(Res.string.flow_notify_budget_sample_title),
                body = stringResource(
                    Res.string.flow_notify_budget_sample_body,
                    samples.budgetSpent,
                    samples.budgetLimit,
                ),
            )
            ExampleNotification(
                icon = Icons.Outlined.EventRepeat,
                title = stringResource(Res.string.flow_notify_upcoming_sample_title),
                body = stringResource(Res.string.flow_notify_upcoming_sample_body),
            )
            ExampleNotification(
                icon = Icons.Outlined.BarChart,
                title = stringResource(Res.string.flow_notify_weekly_sample_title),
                body = stringResource(Res.string.flow_notify_weekly_sample_body, samples.week),
            )
            ExampleNotification(
                icon = Icons.Outlined.NotificationsActive,
                title = stringResource(Res.string.flow_notify_daily_sample_title),
                body = stringResource(Res.string.flow_notify_daily_sample_body),
            )
        },
    ) { measurables, constraints ->
        val cards = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val space = gap.roundToPx()
        val height = cards.sumOf { it.height } + space * (cards.size - 1)

        layout(constraints.maxWidth, height) {
            cards.forEachIndexed { index, card ->
                card.placeWithLayer(0, 0) {
                    val time = progress.value
                    // Every newer card that has arrived pushes this one down.
                    var y = 0f
                    for (newer in index + 1 until cards.size) {
                        y += arrived(time, newer) * (cards[newer].height + space)
                    }
                    val shown = arrived(time, index)
                    translationY = y - (1f - shown) * 32.dp.toPx()
                    alpha = shown * leaving(time)
                    scaleX = 0.9f + shown / 10f
                    scaleY = 0.9f + shown / 10f
                }
            }
        }
    }
}

private fun arrived(time: Float, index: Int): Float {
    val from = FIRST_ARRIVAL + index * ARRIVAL_GAP
    return part(time, from, from + ARRIVAL_LENGTH)
}

@Composable
private fun ExampleNotification(icon: ImageVector, title: String, body: String) {
    EmCard(modifier = Modifier.fillMaxWidth(), variant = EmCardVariant.Filled) {
        Row(
            modifier = Modifier.padding(
                horizontal = EmTheme.spacing.lg,
                vertical = EmTheme.spacing.md,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmIconTile(icon = icon)
            Spacer(modifier = Modifier.width(EmTheme.spacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xxs)) {
                EmText(text = title, role = EmTextRole.ItemTitle)
                EmText(text = body, role = EmTextRole.Supporting, color = EmTextColor.Supporting)
            }
        }
    }
}
