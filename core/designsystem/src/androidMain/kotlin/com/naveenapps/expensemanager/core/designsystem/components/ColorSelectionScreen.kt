package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.choose_color
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import org.jetbrains.compose.resources.stringResource

val colors = listOf(
    // Reds
    "#F44336",
    "#E53935",
    "#D32F2F",
    "#B71C1C",

    // Pinks
    "#E91E63",
    "#D81B60",
    "#C2185B",
    "#AD1457",

    // Purples
    "#9C27B0",
    "#8E24AA",
    "#7B1FA2",
    "#6A1B9A",

    // Deep Purples
    "#673AB7",
    "#5E35B1",
    "#512DA8",
    "#4527A0",

    // Indigo
    "#3F51B5",
    "#3949AB",
    "#303F9F",
    "#283593",

    // Blues
    "#2196F3",
    "#1E88E5",
    "#1976D2",
    "#1565C0",

    // Teal
    "#009688",
    "#00897B",
    "#00796B",
    "#00695C",

    // Greens
    "#4CAF50",
    "#43A047",
    "#388E3C",
    "#2E7D32",

    // Lime / Yellow-Green
    "#7CB342",
    "#689F38",
    "#558B2F",
    "#33691E",

    // Orange
    "#FF9800",
    "#FB8C00",
    "#F57C00",
    "#EF6C00",

    // Deep Orange
    "#FF5722",
    "#F4511E",
    "#E64A19",
    "#D84315",

    // Brown
    "#795548",
    "#6D4C41",
    "#5D4037",
    "#4E342E",

    // Blue Grey
    "#607D8B",
    "#546E7A",
    "#455A64",
    "#37474F",

    // Grey / Neutral
    "#757575",
    "#616161",
    "#424242",
    "#212121",
)

@Composable
fun ColorSelectionScreen(
    selectedColorValue: Int? = null,
    onColorPicked: ((Int) -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        // Header
        EmText(
            text = stringResource(Res.string.choose_color),
            modifier = Modifier.padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.md),
            role = EmTextRole.SectionTitle,
        )

        // Selected color preview
        selectedColorValue?.let { colorInt ->
            val previewColor = Color(colorInt)
            Surface(
                shape = EmTheme.shapes.md,
                color = EmTheme.colors.scheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
            ) {
                Row(
                    modifier = Modifier.padding(EmTheme.spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(EmTheme.shapes.pill)
                            .background(previewColor)
                            .then(
                                if (previewColor.luminance() > 0.9f) {
                                    Modifier.border(
                                        1.dp,
                                        Color.Black.tint(),
                                        EmTheme.shapes.pill,
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    )
                    EmText(
                        text = String.format("#%06X", 0xFFFFFF and colorInt).uppercase(),
                        role = EmTextRole.Code,
                        color = EmTextColor.Supporting,
                    )
                }
            }
        }

        // Color grid
        LazyVerticalGrid(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            contentPadding = PaddingValues(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.md),
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
        ) {
            items(colors, key = { it }) { colorString ->
                val parsedColorInt = colorString.toColorInt()
                val itemColor = Color(parsedColorInt)
                val isSelected = parsedColorInt == selectedColorValue
                val isLight = itemColor.luminance() > 0.85f

                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 0.85f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "scale",
                )

                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(EmTheme.shapes.pill)
                        .background(itemColor)
                        .then(
                            if (isLight) {
                                Modifier.border(
                                    1.dp,
                                    Color.Black.tint(),
                                    EmTheme.shapes.pill,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    2.5.dp,
                                    EmTheme.colors.scheme.outline,
                                    EmTheme.shapes.pill,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clickable { onColorPicked?.invoke(parsedColorInt) },
                    contentAlignment = Alignment.Center,
                ) {
                    val checkAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = tween(200),
                        label = "check_alpha",
                    )

                    if (checkAlpha > 0f) {
                        EmIcon(
                            icon = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier
                                .graphicsLayer { alpha = checkAlpha },
                            size = EmTheme.icons.md,
                            tint = if (itemColor.luminance() > 0.5f) Color.Black else Color.White,
                        )
                    }
                }
            }

            item(span = { GridItemSpan(this.maxLineSpan) }) {
                Spacer(modifier = Modifier.height(EmTheme.spacing.xxxl))
            }
        }
    }
}

@EmPreviews
@Composable
private fun ColorSelectionPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        ColorSelectionScreen(
            selectedColorValue = colors[2].toColorInt(), // Example: Selects "#D32F2F"
            onColorPicked = {},
        )
    }
}
