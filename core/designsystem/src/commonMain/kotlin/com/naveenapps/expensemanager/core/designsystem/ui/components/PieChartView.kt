package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.TextComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.pie.PieChart
import com.patrykandpatrick.vico.compose.pie.PieChartHost
import com.patrykandpatrick.vico.compose.pie.PieChartMeasuringContext
import com.patrykandpatrick.vico.compose.pie.PieSize
import com.patrykandpatrick.vico.compose.pie.data.PieChartModelProducer
import com.patrykandpatrick.vico.compose.pie.data.PieValueFormatter
import com.patrykandpatrick.vico.compose.pie.data.pieModel
import com.patrykandpatrick.vico.compose.pie.rememberPieChart
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class PieChartUiData(
    val name: String,
    val value: Float,
    val color: Int,
)

private const val HOLE_RATIO = 0.76f
private val SliceSpacing = 2.dp
private const val LINE_ALPHA = 0.8f

// Where Vico puts an outside name: this far beyond the ring, to the left or right of it.
private val LabelLineLength = 8.dp

/**
 * A donut of [chartData] (Vico pie chart) with [totalAmountText] in the hole. Unless
 * [hideValues], each slice has its name outside it, on a line in the slice's colour. A name that
 * would be drawn over a bigger slice's name is left out (see [labelledSlices]); the screen is
 * expected to list all of them separately.
 */
@Composable
fun PieChartView(
    totalAmountText: String,
    chartData: List<PieChartUiData>,
    modifier: Modifier = Modifier,
    chartAreaHeight: Dp = 200.dp,
    hideValues: Boolean = false,
) {
    // Vico needs at least one value; slices of 0 draw nothing anyway.
    val slices = chartData.filter { it.value > 0f }.withDonutHoleFix()

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (slices.isNotEmpty()) {
            DonutChart(slices, chartAreaHeight, hideValues)
        }
        EmText(
            text = totalAmountText,
            role = if (hideValues) EmTextRole.Label else EmTextRole.SectionTitle,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DonutChart(
    slices: List<PieChartUiData>,
    chartAreaHeight: Dp,
    hideValues: Boolean,
) {
    val labelText = rememberTextComponent(
        style = MaterialTheme.typography.labelSmall.copy(color = EmTheme.colors.scheme.onSurface),
    )
    val labelStyle = MaterialTheme.typography.labelSmall
    val labelHeight = with(LocalDensity.current) { labelStyle.lineHeight.toDp() }
    // The ring is at least as wide as the hole, so names are never closer together than this assumes.
    val labelRadius = chartAreaHeight * HOLE_RATIO / 2f + LabelLineLength
    val sliceProvider = remember(slices, hideValues, labelText, labelHeight, labelRadius) {
        val labelled = if (hideValues) {
            emptySet()
        } else {
            labelledSlices(
                values = slices.map { it.value },
                names = slices.map { it.name },
                labelRadius = labelRadius.value,
                labelHeight = labelHeight.value,
            )
        }
        val styles = slices.mapIndexed { index, slice ->
            sliceStyle(slice, labelText.takeIf { index in labelled })
        }
        PieChart.SliceProvider { _, index, _ -> styles[index % styles.size] }
    }
    // Outside labels show the category name rather than the amount.
    val names = remember(slices) { slices.map { it.name } }
    val valueFormatter = remember(names) {
        object : PieValueFormatter {
            override fun format(context: PieChartMeasuringContext, value: Float, index: Int): CharSequence = names.getOrElse(index) { "" }
        }
    }
    val chart = rememberPieChart(
        sliceProvider = sliceProvider,
        spacing = if (slices.count { it.name.isNotEmpty() } > 1) SliceSpacing else 0.dp,
        innerSize = PieSize.Inner.fixed(chartAreaHeight * HOLE_RATIO),
        valueFormatter = valueFormatter,
    )
    val modelProducer = remember { PieChartModelProducer() }
    LaunchedEffect(slices) {
        modelProducer.runTransaction {
            pieModel { series(slices.map { it.value }) }
        }
    }
    PieChartHost(
        chart = chart,
        modelProducer = modelProducer,
        chartAreaHeight = chartAreaHeight,
    )
}

/**
 * Which slices can have their name outside the ring without two names overlapping.
 *
 * A name sits level with the middle of its slice, [labelRadius] from the centre, on the left or the
 * right of the ring; slices run clockwise from the top, as Vico draws them. Names on opposite sides
 * grow away from each other, so only names on the same side, closer than [labelHeight] vertically,
 * collide. Bigger slices are placed first, so it is the smaller one that loses its name.
 */
internal fun labelledSlices(
    values: List<Float>,
    names: List<String>,
    labelRadius: Float,
    labelHeight: Float,
): Set<Int> {
    val total = values.sum()
    if (total <= 0f) return emptySet()
    var start = -90f
    val positions = values.map { value ->
        val sweep = value / total * 360f
        val middle = (start + sweep / 2f) * (PI.toFloat() / 180f)
        start += sweep
        (cos(middle) >= 0f) to (sin(middle) * labelRadius)
    }
    val placed = mutableListOf<Int>()
    values.indices
        .filter { names[it].isNotEmpty() }
        .sortedByDescending { values[it] }
        .forEach { index ->
            val (right, y) = positions[index]
            val collides = placed.any { other ->
                positions[other].first == right && abs(positions[other].second - y) < labelHeight
            }
            if (!collides) placed += index
        }
    return placed.toSet()
}

// Vico draws a single value as a full pie, ignoring the hole (vico issue #1614). A second,
// invisible sliver keeps it a donut until that's fixed.
private const val SLIVER_FRACTION = 1e-4f

private fun List<PieChartUiData>.withDonutHoleFix(): List<PieChartUiData> = if (size == 1) {
    this + PieChartUiData(name = "", value = first().value * SLIVER_FRACTION, color = Color.Transparent.toArgb())
} else {
    this
}

private fun sliceStyle(slice: PieChartUiData, label: TextComponent?): PieChart.Slice {
    val color = Color(slice.color)
    if (slice.name.isEmpty()) return PieChart.Slice(fill = Fill(color))
    return PieChart.Slice(
        fill = Fill(color),
        label = label?.let {
            PieChart.SliceLabel.Outside(textComponent = it, lineColor = color.copy(alpha = LINE_ALPHA))
        },
    )
}
