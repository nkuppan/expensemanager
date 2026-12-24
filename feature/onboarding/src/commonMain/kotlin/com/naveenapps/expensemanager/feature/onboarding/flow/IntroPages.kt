package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Work
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountKind
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountSize
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountText
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconTile
import com.naveenapps.expensemanager.core.designsystem.em.EmListItem
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import com.naveenapps.expensemanager.feature.onboarding.resources.Res
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_bills_added
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_bills_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_bills_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_budget_alert
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_budget_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_budget_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_charts_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_charts_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_debts_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_debts_part
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_debts_settled
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_debts_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_debts_you
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_help_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_sample_bank
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_sample_cash
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_sample_food
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_sample_salary
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_sample_spent
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_sample_today
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_sample_transport
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_welcome_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_welcome_title
import kotlin.math.PI
import kotlin.math.cos
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// The first two introduction pages; each acts out its own text. Timing is in SceneMotion.kt.

@Composable
internal fun WelcomePage(samples: SampleAmounts) {
    val progress = rememberLoop(9_000)

    // A picture of the app, not content: TalkBack goes straight to the heading.
    Spacer(modifier = Modifier.height(EmTheme.spacing.sm))
    Box(modifier = Modifier.clearAndSetSemantics { }) {
        Column {
            EmCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(top = EmTheme.spacing.lg)) {
                    EmText(
                        text = stringResource(Res.string.flow_sample_today),
                        modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
                        role = EmTextRole.Overline,
                        color = EmTextColor.Supporting,
                    )
                    SampleRow(
                        icon = Icons.Outlined.Restaurant,
                        title = Res.string.flow_sample_food,
                        account = Res.string.flow_sample_cash,
                        amount = samples.food,
                        kind = EmAmountKind.Expense,
                        modifier = Modifier.slideIn(progress, 0.03f, 0.12f),
                        amountModifier = Modifier.pulse(progress, 0.11f),
                    )
                    SampleRow(
                        icon = Icons.Outlined.DirectionsBus,
                        title = Res.string.flow_sample_transport,
                        account = Res.string.flow_sample_bank,
                        amount = samples.transport,
                        kind = EmAmountKind.Expense,
                        modifier = Modifier.slideIn(progress, 0.14f, 0.23f),
                        amountModifier = Modifier.pulse(progress, 0.22f),
                    )
                    SampleRow(
                        icon = Icons.Outlined.Work,
                        title = Res.string.flow_sample_salary,
                        account = Res.string.flow_sample_bank,
                        amount = samples.salary,
                        kind = EmAmountKind.Income,
                        modifier = Modifier.slideIn(progress, 0.25f, 0.34f),
                        amountModifier = Modifier.pulse(progress, 0.33f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(EmTheme.spacing.md))
            EmCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.xl),
                ) {
                    SpendingDonut(progress = progress, total = samples.spent)
                    Column(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md)) {
                        Legend(Res.string.flow_sample_food, "67%", true, Modifier.slideIn(progress, 0.48f, 0.58f))
                        Legend(Res.string.flow_sample_transport, "33%", false, Modifier.slideIn(progress, 0.60f, 0.70f))
                    }
                }
            }
        }
        val amber = EmTheme.colors.warning.tint().compositeOver(EmTheme.colors.scheme.surfaceContainerLowest)
        val green = EmTheme.colors.scheme.primaryContainer
        FloatingCoin(
            symbol = samples.symbol,
            size = 40.dp,
            container = amber,
            content = EmTheme.colors.warning,
            phase = 0f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 8.dp, y = (-14).dp),
        )
        FloatingCoin(
            symbol = samples.symbol,
            size = 30.dp,
            container = green,
            content = EmTheme.colors.scheme.onPrimaryContainer,
            phase = 0.33f,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-14).dp, y = 208.dp),
        )
        FloatingCoin(
            symbol = samples.symbol,
            size = 24.dp,
            container = amber,
            content = EmTheme.colors.warning,
            phase = 0.66f,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-36).dp, y = 14.dp),
        )
    }
    Spacer(modifier = Modifier.height(EmTheme.spacing.xl))
    PageHeading(Res.string.flow_welcome_title, Res.string.flow_welcome_body)
}

@Composable
private fun SampleRow(
    icon: ImageVector,
    title: StringResource,
    account: StringResource,
    amount: String,
    kind: EmAmountKind,
    modifier: Modifier = Modifier,
    amountModifier: Modifier = Modifier,
) {
    EmListItem(
        title = stringResource(title),
        modifier = modifier,
        supporting = stringResource(account),
        leading = { EmIconTile(icon = icon) },
        trailing = { EmAmountText(amount = amount, modifier = amountModifier, kind = kind) },
    )
}

/** A short bump in size at [at], as the amount lands. */
private fun Modifier.pulse(progress: State<Float>, at: Float): Modifier = graphicsLayer {
    val scale = track(progress.value, at to 1f, at + 0.03f to 1.3f, at + 0.07f to 1f)
    scaleX = scale
    scaleY = scale
}

/** A coin bobbing beside the cards; [phase] keeps the three out of step. */
@Composable
private fun FloatingCoin(
    symbol: String,
    size: Dp,
    container: Color,
    content: Color,
    phase: Float,
    modifier: Modifier = Modifier,
) {
    val progress = rememberLoop(3_600)
    Box(
        modifier = modifier
            .graphicsLayer {
                val up = (1f - cos(2 * PI * (progress.value + phase)).toFloat()) / 2f
                translationY = -14.dp.toPx() * up
                rotationZ = -8f + 18f * up
            }
            .size(size)
            .background(container, EmTheme.shapes.pill),
        contentAlignment = Alignment.Center,
    ) {
        EmText(text = symbol, color = content, role = EmTextRole.Label, maxLines = 1)
    }
}

@Composable
private fun SpendingDonut(progress: State<Float>, total: String) {
    val track = EmTheme.colors.scheme.outlineVariant
    val first = EmTheme.colors.scheme.primary
    val second = EmTheme.colors.warning
    Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(90.dp)) {
            val stroke = Stroke(width = 14.dp.toPx())
            val value = progress.value
            val fade = leaving(value)
            drawArc(color = track, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = stroke)
            drawArc(
                color = first,
                startAngle = -90f,
                sweepAngle = 240f * part(value, 0.40f, 0.56f),
                useCenter = false,
                alpha = fade,
                style = stroke,
            )
            drawArc(
                color = second,
                startAngle = 150f,
                sweepAngle = 120f * part(value, 0.56f, 0.66f),
                useCenter = false,
                alpha = fade,
                style = stroke,
            )
        }
        Column(
            modifier = Modifier.popIn(progress, 0.52f, 0.66f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmAmountText(amount = total, size = EmAmountSize.Small)
            EmText(
                text = stringResource(Res.string.flow_sample_spent),
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
            )
        }
    }
}

@Composable
private fun Legend(label: StringResource, share: String, isFirst: Boolean, modifier: Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    if (isFirst) EmTheme.colors.scheme.primary else EmTheme.colors.warning,
                    EmTheme.shapes.xs,
                ),
        )
        EmText(text = stringResource(label), role = EmTextRole.Supporting)
        EmText(text = share, role = EmTextRole.Label)
    }
}

@Composable
internal fun HelpPage(samples: SampleAmounts) {
    // One card at a time is outlined, to lead the eye down the page.
    val spotlight = rememberLoop(10_000)
    val highlighted = remember(spotlight) { derivedStateOf { (spotlight.value * 4).toInt().coerceIn(0, 3) } }

    PageHeading(Res.string.flow_help_title, Res.string.flow_help_body)
    Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
    Column(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
        HelpCard(
            index = 0,
            title = Res.string.flow_help_budget_title,
            body = Res.string.flow_help_budget_body,
            highlighted = highlighted,
            leading = { EmIconTile(icon = Icons.Outlined.PieChart) },
        ) { BudgetScene() }
        HelpCard(
            index = 1,
            title = Res.string.flow_help_bills_title,
            body = Res.string.flow_help_bills_body,
            highlighted = highlighted,
            leading = { SpinningRepeatTile() },
        ) { BillsScene() }
        HelpCard(
            index = 2,
            title = Res.string.flow_help_debts_title,
            body = Res.string.flow_help_debts_body,
            highlighted = highlighted,
            leading = { EmIconTile(icon = Icons.Outlined.People) },
        ) { DebtsScene(samples.symbol) }
        HelpCard(
            index = 3,
            title = Res.string.flow_help_charts_title,
            body = Res.string.flow_help_charts_body,
            highlighted = highlighted,
            leading = { EmIconTile(icon = Icons.Outlined.BarChart) },
        ) { ChartScene() }
    }
}

@Composable
private fun HelpCard(
    index: Int,
    title: StringResource,
    body: StringResource,
    highlighted: State<Int>,
    leading: @Composable () -> Unit,
    scene: @Composable () -> Unit,
) {
    val entrance = rememberEntrance(delayMillis = 150 * (index + 1))
    EmCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entrance.value
                translationX = (1f - entrance.value) * 80.dp.toPx()
            },
        selected = highlighted.value == index,
    ) {
        EmListItem(
            title = stringResource(title),
            supporting = stringResource(body),
            leading = leading,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = EmTheme.spacing.lg)
                .clearAndSetSemantics { },
            contentAlignment = Alignment.CenterStart,
        ) { scene() }
        Spacer(modifier = Modifier.height(EmTheme.spacing.sm))
    }
}

/** The repeat arrows turning once per loop. */
@Composable
private fun SpinningRepeatTile() {
    val progress = rememberLoop(4_000)
    Box(
        modifier = Modifier
            .size(EmTheme.icons.tile)
            .background(EmTheme.colors.scheme.primary.tint(), EmTheme.shapes.md),
        contentAlignment = Alignment.Center,
    ) {
        EmIcon(
            icon = Icons.Outlined.Autorenew,
            contentDescription = null,
            modifier = Modifier.graphicsLayer { rotationZ = 360f * part(progress.value, 0.3f, 0.6f) },
            tint = EmTheme.colors.scheme.primary,
        )
    }
}

@Composable
private fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = EmTheme.colors.scheme.primaryContainer,
    content: Color = EmTheme.colors.scheme.onPrimaryContainer,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .background(container, EmTheme.shapes.pill)
            .padding(horizontal = EmTheme.spacing.md, vertical = EmTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.xs),
    ) {
        if (icon != null) {
            EmIcon(icon = icon, contentDescription = null, size = 12.dp, tint = content)
        }
        EmText(text = text, color = content, role = EmTextRole.Badge)
    }
}

/** A budget filling up until it warns. */
@Composable
private fun BudgetScene() {
    val progress = rememberLoop(4_000)
    val warn by remember(progress) { derivedStateOf { progress.value > 0.55f } }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(EmTheme.shapes.pill)
                .background(EmTheme.colors.scheme.surfaceContainerHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(10.dp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = part(progress.value, 0f, 0.65f)
                    }
                    .background(if (warn) EmTheme.colors.warning else EmTheme.colors.scheme.primary),
            )
        }
        Pill(
            text = stringResource(Res.string.flow_help_budget_alert),
            modifier = Modifier.popIn(progress, 0.60f, 0.70f),
            container = EmTheme.colors.warning.tint(),
            content = EmTheme.colors.warning,
            icon = Icons.Outlined.Notifications,
        )
    }
}

/** The days passing until the rent is added on the 1st. */
@Composable
private fun BillsScene() {
    val progress = rememberLoop(4_000)
    // The days run right to left in right-to-left languages, and so does the marker.
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .graphicsLayer {
                        val step = part(progress.value, 0f, 0.12f) +
                            part(progress.value, 0.16f, 0.28f) +
                            part(progress.value, 0.32f, 0.44f)
                        translationX = step * 28.dp.toPx() * direction
                    }
                    .background(EmTheme.colors.scheme.primaryContainer, EmTheme.shapes.sm),
            )
            Row {
                listOf("28", "29", "30", "1", "2").forEach { day ->
                    Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        EmText(text = day, role = if (day == "1") EmTextRole.Badge else EmTextRole.Supporting)
                    }
                }
            }
        }
        Pill(
            text = stringResource(Res.string.flow_help_bills_added),
            modifier = Modifier.popIn(progress, 0.44f, 0.56f),
            container = EmTheme.colors.scheme.primary,
            content = EmTheme.colors.scheme.onPrimary,
        )
    }
}

/** Money lent out, then coming back in two parts. */
@Composable
private fun DebtsScene(symbol: String) {
    val progress = rememberLoop(5_000)
    val dash = EmTheme.colors.scheme.outlineVariant
    // graphicsLayer moves in screen pixels, so the direction is flipped by hand.
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.width(196.dp), contentAlignment = Alignment.CenterStart) {
            Canvas(
                modifier = Modifier
                    .padding(start = 36.dp)
                    .width(124.dp)
                    .height(2.dp),
            ) {
                drawLine(
                    color = dash,
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2),
                    strokeWidth = size.height,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                )
            }
            PersonDot(
                text = stringResource(Res.string.flow_help_debts_you),
                container = EmTheme.colors.scheme.primary,
                content = EmTheme.colors.scheme.onPrimary,
            )
            PersonDot(
                text = "A",
                container = EmTheme.colors.scheme.surfaceContainerHigh,
                content = EmTheme.colors.scheme.onSurface,
                modifier = Modifier.offset(x = 166.dp),
            )
            Box(
                modifier = Modifier
                    .offset(x = 30.dp)
                    .graphicsLayer {
                        val value = progress.value
                        val there = part(value, 0.06f, 0.28f) - part(value, 0.36f, 0.52f) +
                            part(value, 0.58f, 0.60f) - part(value, 0.60f, 0.78f)
                        translationX = 116.dp.toPx() * there * direction
                    }
                    .size(20.dp)
                    .background(
                        EmTheme.colors.warning.tint().compositeOver(EmTheme.colors.scheme.surfaceContainerLowest),
                        EmTheme.shapes.pill,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                EmText(text = symbol, color = EmTheme.colors.warning, role = EmTextRole.Badge, maxLines = 1)
            }
        }
        Box(contentAlignment = Alignment.CenterEnd) {
            Pill(
                text = stringResource(Res.string.flow_help_debts_part),
                modifier = Modifier.graphicsLayer {
                    alpha = part(progress.value, 0.50f, 0.56f) - part(progress.value, 0.76f, 0.80f)
                },
                container = EmTheme.colors.warning.tint(),
                content = EmTheme.colors.warning,
            )
            Pill(
                text = stringResource(Res.string.flow_help_debts_settled),
                modifier = Modifier.popIn(progress, 0.80f, 0.88f),
            )
        }
    }
}

@Composable
private fun PersonDot(text: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(30.dp)
            .background(container, EmTheme.shapes.pill),
        contentAlignment = Alignment.Center,
    ) {
        EmText(text = text, color = content, role = EmTextRole.Badge, maxLines = 1)
    }
}

/** Bars growing one after another, then a line drawn across them. */
@Composable
private fun ChartScene() {
    val progress = rememberLoop(4_000)
    val bar = EmTheme.colors.scheme.primaryContainer
    val accent = EmTheme.colors.scheme.primary
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val heights = listOf(18, 28, 14, 34, 22, 38, 26)
    // Where the line passes over each bar, from the top of the 40dp picture.
    val points = listOf(24, 14, 28, 8, 20, 4, 16)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            heights.forEachIndexed { index, height ->
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(height.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            val local = (progress.value - index * 0.025f + 1f) % 1f
                            scaleY = part(local, 0f, 0.30f) - part(local, 0.88f, 1f)
                        }
                        .background(if (index == heights.lastIndex) accent else bar, EmTheme.shapes.xs),
                )
            }
        }
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                // Its own layer, so redrawing the line doesn't redraw the card under it.
                .graphicsLayer { }
                .drawWithCache {
                    val barWidth = 28.dp.toPx()
                    val gap = (size.width - barWidth) / (points.size - 1)
                    val line = Path()
                    points.forEachIndexed { index, y ->
                        val x = barWidth / 2 + index * gap
                        val mirrored = if (isRtl) size.width - x else x
                        if (index == 0) line.moveTo(mirrored, y.dp.toPx()) else line.lineTo(mirrored, y.dp.toPx())
                    }
                    val measure = PathMeasure()
                    measure.setPath(line, false)
                    val length = measure.length
                    val drawn = Path()
                    val stroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    onDrawBehind {
                        drawn.reset()
                        measure.getSegment(0f, length * part(progress.value, 0.30f, 0.65f), drawn, true)
                        drawPath(
                            path = drawn,
                            color = accent,
                            alpha = 1f - part(progress.value, 0.88f, 1f),
                            style = stroke,
                        )
                    }
                },
        )
    }
}
