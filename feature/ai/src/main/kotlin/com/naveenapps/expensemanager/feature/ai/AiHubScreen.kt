package com.naveenapps.expensemanager.feature.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmChipVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.model.ai.AiChatEntry
import com.naveenapps.expensemanager.core.model.ai.AiMonthlyReport
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AiHubScreen(viewModel: AiHubViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AiHubScreenContent(state = state, onAction = viewModel::processAction)
}

@Composable
internal fun AiHubScreenContent(
    state: AiHubState,
    onAction: (AiHubAction) -> Unit,
) {
    EmScaffold(
        topBar = {
            EmTopBar(
                title = stringResource(R.string.ai_hub_title),
                actions = {
                    EmChip(
                        label = stringResource(R.string.ai_refresh),
                        onClick = { onAction.invoke(AiHubAction.Refresh) },
                        variant = EmChipVariant.Suggestion,
                    )
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                val tabs = listOf(
                    R.string.ai_tab_analysis,
                    R.string.ai_tab_advisor,
                    R.string.ai_tab_chat,
                )
                tabs.forEachIndexed { index, label ->
                    EmChip(
                        label = stringResource(label),
                        selected = state.tab == index,
                        onClick = { onAction.invoke(AiHubAction.SelectTab(index)) },
                    )
                }
            }

            if (state.isLoading) {
                EmText(text = stringResource(R.string.ai_loading), role = EmTextRole.Supporting)
            }

            when (state.tab) {
                0 -> AnalysisTab(state.report)
                1 -> AdvisorTab(state.advice)
                else -> ChatTab(state, onAction)
            }
        }
    }
}

@Composable
private fun AnalysisTab(report: AiMonthlyReport?) {
    if (report == null) {
        EmText(stringResource(R.string.ai_no_data), role = EmTextRole.Supporting)
        return
    }
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
    ) {
        EmCard {
            Column(Modifier.padding(EmTheme.spacing.md), Arrangement.spacedBy(EmTheme.spacing.xs)) {
                EmText(stringResource(R.string.ai_total_expense), role = EmTextRole.Label)
                EmText(report.totalExpense, role = EmTextRole.ItemTitle, color = EmTextColor.Expense)
                EmDivider()
                EmText(stringResource(R.string.ai_total_income), role = EmTextRole.Label)
                EmText(report.totalIncome, role = EmTextRole.ItemTitle, color = EmTextColor.Income)
                EmDivider()
                EmText(stringResource(R.string.ai_savings_rate), role = EmTextRole.Label)
                EmText(report.savingsRate, role = EmTextRole.ItemTitle)
            }
        }
        report.comparison?.let {
            EmCard {
                EmText(stringResource(R.string.ai_comparison), role = EmTextRole.Label)
                EmText(it, role = EmTextRole.Body)
            }
        }
        if (report.topCategories.isNotEmpty()) {
            EmCard {
                Column(Modifier.padding(EmTheme.spacing.md), Arrangement.spacedBy(EmTheme.spacing.xs)) {
                    EmText(stringResource(R.string.ai_top_categories), role = EmTextRole.Label)
                    report.topCategories.forEach { line ->
                        EmText("${line.name}: ${line.amount} (${line.sharePercent}%)", role = EmTextRole.Body)
                    }
                }
            }
        }
        report.biggestExpense?.let {
            EmCard {
                EmText(stringResource(R.string.ai_biggest_expense), role = EmTextRole.Label)
                EmText(it, role = EmTextRole.Body)
            }
        }
        report.narrative?.let {
            EmCard {
                EmText(stringResource(R.string.ai_narrative), role = EmTextRole.Label)
                EmText(it, role = EmTextRole.Body)
            }
        }
        if (report.isOffline) OfflineNote()
    }
}

@Composable
private fun AdvisorTab(advice: List<com.naveenapps.expensemanager.core.model.ai.AiBudgetAdviceLine>) {
    if (advice.isEmpty()) {
        EmText(stringResource(R.string.ai_no_budgets), role = EmTextRole.Supporting)
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
        items(advice) { line ->
            EmCard {
                Column(Modifier.padding(EmTheme.spacing.md), Arrangement.spacedBy(EmTheme.spacing.xs)) {
                    EmText(line.title, role = EmTextRole.ItemTitle)
                    EmText(
                        stringResource(R.string.ai_budget_usage, line.percent),
                        role = EmTextRole.Label,
                    )
                    EmText("${line.spent} / ${line.limit}", role = EmTextRole.Body)
                    EmText(line.advice, role = EmTextRole.Body)
                }
            }
        }
    }
}

@Composable
private fun ChatTab(state: AiHubState, onAction: (AiHubAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
        ) {
            items(state.messages) { entry -> ChatBubble(entry) }
        }
        val tips = listOf(
            R.string.ai_tip_spending to stringResource(R.string.ai_tip_spending_label),
            R.string.ai_tip_category to stringResource(R.string.ai_tip_category_label),
            R.string.ai_tip_savings to stringResource(R.string.ai_tip_savings_label),
            R.string.ai_tip_trend to stringResource(R.string.ai_tip_trend_label),
        )
        tips.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
                row.forEach { (_, text) ->
                    EmChip(
                        label = text,
                        onClick = { onAction.invoke(AiHubAction.TipSelected(text)) },
                        modifier = Modifier.weight(1f),
                        variant = EmChipVariant.Suggestion,
                    )
                }
            }
        }
        EmTextField(
            value = state.question,
            onValueChange = { onAction.invoke(AiHubAction.SetQuestion(it)) },
            placeholder = stringResource(R.string.ai_chat_hint),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        EmButton(
            text = stringResource(R.string.ai_send),
            onClick = { onAction.invoke(AiHubAction.Send) },
            enabled = state.question.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ChatBubble(entry: AiChatEntry) {
    EmCard {
        Column(Modifier.padding(EmTheme.spacing.md), Arrangement.spacedBy(EmTheme.spacing.xs)) {
            EmText(
                text = stringResource(if (entry.isUser) R.string.ai_you else R.string.ai_assistant),
                role = EmTextRole.Overline,
                color = EmTextColor.Supporting,
            )
            EmText(entry.text, role = EmTextRole.Body)
            if (entry.isOffline) OfflineNote()
        }
    }
}

@Composable
private fun OfflineNote() {
    EmText(
        text = stringResource(R.string.ai_offline_note),
        role = EmTextRole.Supporting,
        color = EmTextColor.Supporting,
    )
}
