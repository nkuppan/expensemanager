package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.icons.emIconFor
import com.naveenapps.expensemanager.core.designsystem.icons.emPickerIconNames
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.a11y_select_icon
import com.naveenapps.expensemanager.core.designsystem.resources.choose_icon
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun IconSelectionScreen(
    viewModel: IconSelectionViewModel = koinViewModel(),
    onIconPicked: ((String) -> Unit)? = null,
) {
    val icons by viewModel.icons.collectAsStateWithLifecycle()

    IconSelectionComponentContent(
        icons = icons,
        onIconPicked = { selectedIcon ->
            onIconPicked?.invoke(selectedIcon)
        },
    )
}

@Composable
fun IconSelectionComponentContent(
    icons: List<String>,
    selectedIcon: String? = null,
    onIconPicked: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        // Header
        EmText(
            text = stringResource(Res.string.choose_icon),
            modifier = Modifier.padding(horizontal = EmTheme.spacing.xl, vertical = EmTheme.spacing.md),
            role = EmTextRole.SectionTitle,
        )

        LazyVerticalGrid(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            contentPadding = PaddingValues(horizontal = EmTheme.spacing.xl, vertical = EmTheme.spacing.md),
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
        ) {
            items(icons, key = { it }) { icon ->
                val isSelected = icon == selectedIcon

                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 0.9f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "scale",
                )

                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        EmTheme.colors.scheme.primaryContainer
                    } else {
                        EmTheme.colors.scheme.surfaceContainerHigh
                    },
                    animationSpec = tween(200),
                    label = "bg_color",
                )

                val tintColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        EmTheme.colors.scheme.onPrimaryContainer
                    } else {
                        EmTheme.colors.scheme.onSurfaceVariant
                    },
                    animationSpec = tween(200),
                    label = "tint_color",
                )

                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(EmTheme.shapes.md)
                        .background(bgColor)
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    2.dp,
                                    EmTheme.colors.scheme.primary,
                                    EmTheme.shapes.md,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clickable { onIconPicked.invoke(icon) },
                    contentAlignment = Alignment.Center,
                ) {
                    EmIcon(
                        painter = painterResource(emIconFor(icon)),
                        contentDescription = stringResource(Res.string.a11y_select_icon),
                        tint = tintColor,
                    )
                }
            }

            item(span = { GridItemSpan(this.maxLineSpan) }) {
                Spacer(modifier = Modifier.height(EmTheme.spacing.xxxl))
            }
        }
    }
}

@Preview
@Composable
private fun ColorSelectionPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        IconSelectionComponentContent(
            icons = emPickerIconNames,
            onIconPicked = {},
        )
    }
}
