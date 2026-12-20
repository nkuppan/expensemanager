package com.naveenapps.expensemanager.feature.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AiGuideScreen(viewModel: AiGuideViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AiGuideScreenContent(state = state, onAction = viewModel::processAction)
}

@Composable
internal fun AiGuideScreenContent(
    state: AiGuideState,
    onAction: (AiGuideAction) -> Unit,
) {
    EmScaffold(
        topBar = {
            EmTopBar(
                title = stringResource(R.string.ai_guide_title),
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = { onAction.invoke(AiGuideAction.Finish) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
        ) {
            EmText(
                text = stringResource(R.string.ai_guide_step, state.step + 1, TOTAL),
                role = EmTextRole.Supporting,
            )

            EmCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
                ) {
                    EmIconButton(
                        icon = iconFor(state.step),
                        contentDescription = stringResource(titleFor(state.step)),
                        onClick = {},
                        enabled = false,
                    )
                    EmText(
                        text = stringResource(titleFor(state.step)),
                        role = EmTextRole.SectionTitle,
                    )
                    EmText(
                        text = stringResource(bodyFor(state.step)),
                        role = EmTextRole.Body,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                if (state.step > 0) {
                    EmButton(
                        text = stringResource(R.string.ai_guide_back),
                        onClick = { onAction.invoke(AiGuideAction.Previous) },
                        variant = EmButtonVariant.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
                EmButton(
                    text = stringResource(
                        if (state.step == TOTAL - 1) R.string.ai_guide_done else R.string.ai_guide_next,
                    ),
                    onClick = {
                        onAction.invoke(
                            if (state.step == TOTAL - 1) AiGuideAction.Finish else AiGuideAction.Next,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private const val TOTAL = 6

private fun titleFor(step: Int) = when (step) {
    0 -> R.string.ai_guide_1_title
    1 -> R.string.ai_guide_2_title
    2 -> R.string.ai_guide_3_title
    3 -> R.string.ai_guide_4_title
    4 -> R.string.ai_guide_5_title
    else -> R.string.ai_guide_6_title
}

private fun bodyFor(step: Int) = when (step) {
    0 -> R.string.ai_guide_1_body
    1 -> R.string.ai_guide_2_body
    2 -> R.string.ai_guide_3_body
    3 -> R.string.ai_guide_4_body
    4 -> R.string.ai_guide_5_body
    else -> R.string.ai_guide_6_body
}

private fun iconFor(step: Int): ImageVector = when (step) {
    0 -> Icons.Outlined.Chat
    1 -> Icons.Outlined.AutoAwesome
    2 -> Icons.Outlined.PieChart
    3 -> Icons.Outlined.BarChart
    4 -> Icons.Outlined.Lightbulb
    else -> Icons.Outlined.Savings
}
