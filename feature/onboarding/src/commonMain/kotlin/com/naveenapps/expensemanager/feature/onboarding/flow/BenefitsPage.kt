package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import com.naveenapps.expensemanager.feature.onboarding.resources.Res
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_backup_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_backup_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_export_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_export_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_lock_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_lock_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_reminder_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_reminder_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_share_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_share_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_widget_added
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_widget_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefit_widget_title
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefits_body
import com.naveenapps.expensemanager.feature.onboarding.resources.flow_benefits_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// "What you get": six tiles, each with a small looping picture of the feature.

private class Benefit(val title: StringResource, val body: StringResource, val scene: @Composable BoxScope.(symbol: String) -> Unit)

private val benefits = listOf(
    Benefit(Res.string.flow_benefit_reminder_title, Res.string.flow_benefit_reminder_body) { ReminderScene() },
    Benefit(Res.string.flow_benefit_widget_title, Res.string.flow_benefit_widget_body) { WidgetScene() },
    Benefit(Res.string.flow_benefit_share_title, Res.string.flow_benefit_share_body) { ShareScene(it) },
    Benefit(Res.string.flow_benefit_export_title, Res.string.flow_benefit_export_body) { ExportScene() },
    Benefit(Res.string.flow_benefit_backup_title, Res.string.flow_benefit_backup_body) { BackupScene() },
    Benefit(Res.string.flow_benefit_lock_title, Res.string.flow_benefit_lock_body) { LockScene() },
)

@Composable
internal fun BenefitsPage(symbol: String) {
    PageHeading(Res.string.flow_benefits_title, Res.string.flow_benefits_body)
    Spacer(modifier = Modifier.height(EmTheme.spacing.xl))
    Column(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
        benefits.chunked(2).forEachIndexed { row, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
                pair.forEachIndexed { column, benefit ->
                    BenefitTile(benefit, symbol, index = row * 2 + column, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BenefitTile(benefit: Benefit, symbol: String, index: Int, modifier: Modifier = Modifier) {
    val entrance = rememberEntrance(delayMillis = 100 + index * 120)
    EmCard(
        modifier = modifier.graphicsLayer {
            alpha = entrance.value
            translationY = (1f - entrance.value) * 40.dp.toPx()
            scaleX = 0.6f + 0.4f * entrance.value
            scaleY = 0.6f + 0.4f * entrance.value
        },
    ) {
        Column(modifier = Modifier.padding(EmTheme.spacing.md)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(EmTheme.shapes.md)
                    .background(EmTheme.colors.scheme.primary.tint())
                    .clearAndSetSemantics { },
                contentAlignment = Alignment.Center,
            ) {
                benefit.scene(this, symbol)
            }
            Spacer(modifier = Modifier.height(EmTheme.spacing.sm))
            EmText(text = stringResource(benefit.title), role = EmTextRole.SectionTitle, maxLines = 2)
            // Two lines for every tile, so the rows line up.
            EmText(
                text = stringResource(benefit.body) + "\n",
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
                maxLines = 2,
            )
        }
    }
}

/** A bell swinging, with a dot for the new reminder. */
@Composable
private fun BoxScope.ReminderScene() {
    val progress = rememberLoop(2_800)
    EmIcon(
        icon = Icons.Outlined.Notifications,
        contentDescription = null,
        modifier = Modifier.graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 0.08f)
            rotationZ = track(
                progress.value,
                0.10f to 0f,
                0.16f to 22f,
                0.24f to -20f,
                0.32f to 15f,
                0.40f to -10f,
                0.48f to 5f,
                0.56f to 0f,
            )
        },
        size = 44.dp,
        tint = EmTheme.colors.scheme.primary,
    )
    Box(
        modifier = Modifier
            .offset(x = 16.dp, y = (-16).dp)
            .popIn(progress, 0.14f, 0.26f)
            .size(14.dp)
            .background(EmTheme.colors.warning, EmTheme.shapes.pill),
    )
}

/** The widget's add button being pressed, and the entry appearing. */
@Composable
private fun BoxScope.WidgetScene() {
    val progress = rememberLoop(3_000)
    val button = Modifier
        .align(Alignment.CenterStart)
        .padding(start = EmTheme.spacing.lg)
        .size(36.dp)
    Box(
        modifier = button
            .graphicsLayer {
                val spread = part(progress.value, 0.28f, 0.60f)
                alpha = track(progress.value, 0.28f to 0f, 0.32f to 0.5f, 0.60f to 0f)
                scaleX = 1f + 1.4f * spread
                scaleY = 1f + 1.4f * spread
            }
            .background(EmTheme.colors.scheme.primary, EmTheme.shapes.pill),
    )
    Box(
        modifier = button
            .graphicsLayer {
                val scale = track(progress.value, 0.20f to 1f, 0.30f to 0.82f, 0.40f to 1f)
                scaleX = scale
                scaleY = scale
            }
            .background(EmTheme.colors.scheme.primary, EmTheme.shapes.pill),
        contentAlignment = Alignment.Center,
    ) {
        EmIcon(
            icon = Icons.Outlined.Add,
            contentDescription = null,
            size = EmTheme.icons.md,
            tint = EmTheme.colors.scheme.onPrimary,
        )
    }
    Box(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = EmTheme.spacing.sm)
            .popIn(progress, 0.40f, 0.55f)
            .background(EmTheme.colors.scheme.surfaceContainerLowest, EmTheme.shapes.pill)
            .padding(horizontal = EmTheme.spacing.sm, vertical = EmTheme.spacing.xs),
    ) {
        EmText(
            text = stringResource(Res.string.flow_benefit_widget_added),
            color = EmTheme.colors.scheme.primary,
            role = EmTextRole.Badge,
            maxLines = 1,
        )
    }
}

/** A payment screenshot flying into the form, which then fills in. */
@Composable
private fun BoxScope.ShareScene(symbol: String) {
    val progress = rememberLoop(3_600)
    Column(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = EmTheme.spacing.lg)
            .width(62.dp)
            .background(EmTheme.colors.scheme.surfaceContainerLowest, EmTheme.shapes.sm)
            .padding(EmTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
    ) {
        FormLine(1f, EmTheme.colors.scheme.primary) { part(progress.value, 0.46f, 0.56f) * leaving(progress.value) }
        FormLine(0.7f, EmTheme.colors.scheme.outlineVariant) {
            part(progress.value, 0.56f, 0.66f) * leaving(progress.value)
        }
        FormLine(0.85f, EmTheme.colors.scheme.outlineVariant) {
            part(progress.value, 0.66f, 0.76f) * leaving(progress.value)
        }
    }
    Box(
        modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(start = EmTheme.spacing.lg)
            .graphicsLayer {
                val fly = part(progress.value, 0.28f, 0.48f)
                alpha = track(progress.value, 0f to 0f, 0.12f to 1f, 0.28f to 1f, 0.48f to 0f)
                translationX = 52.dp.toPx() * fly
                rotationZ = -8f * (1f - fly)
                scaleX = 1f - 0.6f * fly
                scaleY = 1f - 0.6f * fly
            }
            .size(width = 38.dp, height = 60.dp)
            .background(EmTheme.colors.scheme.inverseSurface, EmTheme.shapes.sm),
        contentAlignment = Alignment.Center,
    ) {
        EmText(
            text = symbol,
            color = EmTheme.colors.scheme.inverseOnSurface,
            role = EmTextRole.SectionTitle,
            maxLines = 1,
        )
    }
}

@Composable
private fun FormLine(width: Float, color: Color, filled: () -> Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(width)
            .height(6.dp)
            .graphicsLayer {
                transformOrigin = TransformOrigin(0f, 0.5f)
                scaleX = filled()
            }
            .background(color, EmTheme.shapes.pill),
    )
}

/** Two files rising out of the app. */
@Composable
private fun BoxScope.ExportScene() {
    val progress = rememberLoop(3_200)
    Row(horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
        FileCard(
            name = "CSV",
            container = EmTheme.colors.scheme.primary,
            content = EmTheme.colors.scheme.onPrimary,
            tilt = -10f,
            shown = { part(progress.value, 0.10f, 0.35f) },
            gone = { part(progress.value, 0.85f, 1f) },
        )
        FileCard(
            name = "PDF",
            container = EmTheme.colors.scheme.error,
            content = EmTheme.colors.scheme.onError,
            tilt = 10f,
            shown = { part(progress.value, 0.22f, 0.47f) },
            gone = { part(progress.value, 0.85f, 1f) },
        )
    }
}

@Composable
private fun FileCard(
    name: String,
    container: Color,
    content: Color,
    tilt: Float,
    shown: () -> Float,
    gone: () -> Float,
) {
    Box(
        modifier = Modifier
            .graphicsLayer {
                alpha = shown() * (1f - gone())
                translationY = (26.dp.toPx() * (1f - shown())) - (22.dp.toPx() * gone())
                rotationZ = tilt * shown()
            }
            .size(width = 42.dp, height = 54.dp)
            .background(container, EmTheme.shapes.sm)
            .padding(bottom = EmTheme.spacing.sm),
        contentAlignment = Alignment.BottomCenter,
    ) {
        EmText(text = name, color = content, role = EmTextRole.Badge, maxLines = 1)
    }
}

/** A shield being ticked. */
@Composable
private fun BoxScope.BackupScene() {
    val progress = rememberLoop(3_200)
    val color = EmTheme.colors.scheme.primary
    Box(
        modifier = Modifier
            .graphicsLayer {
                val spread = part(progress.value, 0.40f, 0.80f)
                alpha = track(progress.value, 0.40f to 0f, 0.46f to 0.8f, 0.80f to 0f)
                scaleX = 0.8f + spread
                scaleY = 0.8f + spread
            }
            .size(48.dp)
            .border(2.dp, color, EmTheme.shapes.pill),
    )
    EmIcon(icon = Icons.Outlined.Shield, contentDescription = null, size = 52.dp, tint = color)
    Canvas(modifier = Modifier.size(52.dp)) {
        val tick = Path().apply {
            moveTo(size.width * 0.36f, size.height * 0.48f)
            lineTo(size.width * 0.46f, size.height * 0.58f)
            lineTo(size.width * 0.65f, size.height * 0.38f)
        }
        val measure = PathMeasure()
        measure.setPath(tick, false)
        val drawn = Path()
        val amount = track(progress.value, 0.15f to 0f, 0.45f to 1f, 0.88f to 1f, 1f to 0f)
        measure.getSegment(0f, measure.length * amount, drawn, true)
        drawPath(
            path = drawn,
            color = color,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** A padlock opening beside a fingerprint. */
@Composable
private fun BoxScope.LockScene() {
    val progress = rememberLoop(3_400)
    val color = EmTheme.colors.scheme.primary
    Row(
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(modifier = Modifier.size(width = 34.dp, height = 44.dp)) {
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            val lift = 6.dp.toPx() * track(progress.value, 0.45f to 0f, 0.58f to 1f, 0.85f to 1f, 1f to 0f)
            val top = 8.dp.toPx() - lift
            val shackle = Path().apply {
                moveTo(size.width * 0.28f, size.height * 0.5f - lift)
                lineTo(size.width * 0.28f, top + size.width * 0.22f)
                cubicTo(
                    size.width * 0.28f,
                    top - size.width * 0.07f,
                    size.width * 0.72f,
                    top - size.width * 0.07f,
                    size.width * 0.72f,
                    top + size.width * 0.22f,
                )
                lineTo(size.width * 0.72f, size.height * 0.5f - lift)
            }
            drawPath(path = shackle, color = color, style = stroke)
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width * 0.08f, size.height * 0.5f),
                size = Size(size.width * 0.84f, size.height * 0.46f),
                cornerRadius = CornerRadius(5.dp.toPx()),
                style = stroke,
            )
        }
        EmIcon(
            icon = Icons.Outlined.Fingerprint,
            contentDescription = null,
            modifier = Modifier.graphicsLayer {
                val scale = track(progress.value, 0.05f to 0.85f, 0.25f to 1.15f, 0.45f to 1f, 0.85f to 1f, 1f to 0.85f)
                scaleX = scale
                scaleY = scale
                alpha = track(progress.value, 0.05f to 0.25f, 0.25f to 1f, 0.85f to 1f, 1f to 0.25f)
            },
            size = 36.dp,
            tint = color,
        )
    }
}
