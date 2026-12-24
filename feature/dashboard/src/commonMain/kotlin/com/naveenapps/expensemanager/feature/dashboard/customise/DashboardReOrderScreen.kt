package com.naveenapps.expensemanager.feature.dashboard.customise

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.components.dragGestureHandler
import com.naveenapps.expensemanager.core.designsystem.components.rememberDragDropListState
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomActionBar
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmCardPosition
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import com.naveenapps.expensemanager.core.model.DashboardSection
import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.customise_dashboard
import com.naveenapps.expensemanager.feature.dashboard.resources.customise_hidden
import com.naveenapps.expensemanager.feature.dashboard.resources.customise_hide_section
import com.naveenapps.expensemanager.feature.dashboard.resources.customise_hint
import com.naveenapps.expensemanager.feature.dashboard.resources.customise_reset
import com.naveenapps.expensemanager.feature.dashboard.resources.customise_save
import com.naveenapps.expensemanager.feature.dashboard.resources.customise_show_section
import com.naveenapps.expensemanager.feature.dashboard.resources.home_debts_title
import com.naveenapps.expensemanager.feature.dashboard.resources.section_accounts
import com.naveenapps.expensemanager.feature.dashboard.resources.section_budgets
import com.naveenapps.expensemanager.feature.dashboard.resources.section_categories
import com.naveenapps.expensemanager.feature.dashboard.resources.section_summary
import com.naveenapps.expensemanager.feature.dashboard.resources.section_transactions
import com.naveenapps.expensemanager.feature.dashboard.resources.section_upcoming
import kotlinx.coroutines.Job
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Customise dashboard: hold and drag Home's sections, like Accounts → Re-order, tap the eye to
 * hide or show one, then Save.
 */
@Composable
fun DashboardReOrderScreen(
    viewModel: DashboardReOrderViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    DashboardReOrderScaffoldView(state = state, onAction = viewModel::processAction)
}

@Composable
internal fun DashboardReOrderScaffoldView(
    state: DashboardReOrderState,
    onAction: (DashboardReOrderAction) -> Unit,
) {
    EmScaffold(
        topBar = {
            EmTopBar(
                title = stringResource(Res.string.customise_dashboard),
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = { onAction(DashboardReOrderAction.ClosePage) },
                actions = {
                    EmButton(
                        text = stringResource(Res.string.customise_reset),
                        onClick = { onAction(DashboardReOrderAction.Reset) },
                        variant = EmButtonVariant.Tertiary,
                    )
                },
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = state.showSaveButton,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                EmBottomActionBar(
                    primaryText = stringResource(Res.string.customise_save),
                    onPrimaryClick = { onAction(DashboardReOrderAction.Save) },
                    primaryIcon = Icons.Default.Done,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EmTheme.spacing.xl, vertical = EmTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                EmIcon(
                    icon = Icons.Rounded.Info,
                    contentDescription = null,
                    size = EmTheme.icons.sm,
                    tint = EmTheme.colors.scheme.onSurfaceVariant,
                )
                EmText(
                    text = stringResource(Res.string.customise_hint),
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Supporting,
                )
            }

            ReOrderContent(
                sections = state.sections,
                hidden = state.hidden,
                onMove = { from, to -> onAction(DashboardReOrderAction.Swap(from, to)) },
                onToggleHidden = { onAction(DashboardReOrderAction.ToggleHidden(it)) },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun ReOrderContent(
    sections: List<DashboardSection>,
    hidden: Set<DashboardSection>,
    onMove: (Int, Int) -> Unit,
    onToggleHidden: (DashboardSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val overscrollJob = remember { mutableStateOf<Job?>(null) }
    val dragDropListState = rememberDragDropListState(onMove = onMove)

    LazyColumn(
        modifier = modifier.dragGestureHandler(coroutineScope, dragDropListState, overscrollJob),
        state = dragDropListState.getLazyListState(),
        contentPadding = PaddingValues(
            start = EmTheme.spacing.lg,
            end = EmTheme.spacing.lg,
            top = EmTheme.spacing.md,
            bottom = 88.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xxs),
    ) {
        itemsIndexed(sections) { index, section ->
            val isDragging = index == dragDropListState.getCurrentIndexOfDraggedListItem()
            val displacementOffset = if (isDragging) {
                dragDropListState.elementDisplacement.takeIf { it != 0f }
            } else {
                null
            }

            EmCard(
                position = EmCardPosition.of(index, sections),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationY = displacementOffset ?: 0f },
            ) {
                DashboardSectionItem(
                    section = section,
                    isDragging = isDragging,
                    isHidden = section in hidden,
                    onToggleHidden = { onToggleHidden(section) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = EmTheme.spacing.lg,
                            end = EmTheme.spacing.xs,
                            top = EmTheme.spacing.sm,
                            bottom = EmTheme.spacing.sm,
                        ),
                )
            }
        }
    }
}

@Composable
private fun DashboardSectionItem(
    section: DashboardSection,
    isDragging: Boolean,
    isHidden: Boolean,
    onToggleHidden: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(section.titleResId)
    // A hidden section stays in the list (it keeps its place) but is dimmed.
    val contentAlpha = if (isHidden) EmTheme.alpha.disabled else 1f

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
    ) {
        EmIcon(
            icon = Icons.Rounded.DragHandle,
            contentDescription = null,
            size = EmTheme.icons.md,
            tint = if (isDragging) {
                EmTheme.colors.scheme.primary
            } else {
                EmTheme.colors.scheme.onSurfaceVariant
            },
        )

        Box(
            modifier = Modifier
                .alpha(contentAlpha)
                .size(40.dp)
                .clip(EmTheme.shapes.md)
                .background(EmTheme.colors.scheme.primary.tint()),
            contentAlignment = Alignment.Center,
        ) {
            EmIcon(
                icon = section.icon,
                contentDescription = null,
                tint = EmTheme.colors.scheme.primary,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .alpha(contentAlpha),
        ) {
            EmText(
                text = title,
                role = EmTextRole.ItemTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isHidden) {
                EmText(
                    text = stringResource(Res.string.customise_hidden),
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Supporting,
                )
            }
        }

        EmIconButton(
            icon = if (isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            contentDescription = stringResource(
                if (isHidden) Res.string.customise_show_section else Res.string.customise_hide_section,
                title,
            ),
            onClick = onToggleHidden,
        )
    }
}

private val DashboardSection.titleResId: StringResource
    get() = when (this) {
        DashboardSection.SUMMARY -> Res.string.section_summary
        DashboardSection.ACCOUNTS -> Res.string.section_accounts
        DashboardSection.CATEGORIES -> Res.string.section_categories
        DashboardSection.BUDGETS -> Res.string.section_budgets
        DashboardSection.TRANSACTIONS -> Res.string.section_transactions
        DashboardSection.UPCOMING -> Res.string.section_upcoming
        DashboardSection.DEBTS -> Res.string.home_debts_title
    }

private val DashboardSection.icon: ImageVector
    get() = when (this) {
        DashboardSection.SUMMARY -> Icons.Outlined.Insights
        DashboardSection.ACCOUNTS -> Icons.Outlined.AccountBalanceWallet
        DashboardSection.CATEGORIES -> Icons.Outlined.DonutLarge
        DashboardSection.BUDGETS -> Icons.Outlined.Savings
        DashboardSection.TRANSACTIONS -> Icons.AutoMirrored.Outlined.ReceiptLong
        DashboardSection.UPCOMING -> Icons.Outlined.EventRepeat
        DashboardSection.DEBTS -> Icons.Outlined.People
    }
