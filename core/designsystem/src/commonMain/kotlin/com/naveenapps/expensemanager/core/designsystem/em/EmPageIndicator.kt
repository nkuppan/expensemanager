package com.naveenapps.expensemanager.core.designsystem.em

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme

/**
 * Dots for a flow of [count] pages, the [current] one drawn wide. [contentDescription] is what
 * TalkBack reads, e.g. "Step 2 of 6".
 */
@Composable
fun EmPageIndicator(
    count: Int,
    current: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        horizontalArrangement = Arrangement.spacedBy(DOT_GAP.dp),
    ) {
        repeat(count) { index ->
            val width by animateDpAsState(
                targetValue = if (index == current) CURRENT_WIDTH.dp else DOT.dp,
                animationSpec = tween(EmTheme.motion.mediumMillis, easing = EmTheme.motion.easing),
                label = "page dot",
            )
            Box(
                modifier = Modifier
                    .height(DOT.dp)
                    .width(width)
                    .background(
                        color = if (index == current) {
                            EmTheme.colors.scheme.primary
                        } else {
                            EmTheme.colors.scheme.outlineVariant
                        },
                        shape = EmTheme.shapes.pill,
                    ),
            )
        }
    }
}

private const val DOT = 6
private const val DOT_GAP = 6
private const val CURRENT_WIDTH = 22
