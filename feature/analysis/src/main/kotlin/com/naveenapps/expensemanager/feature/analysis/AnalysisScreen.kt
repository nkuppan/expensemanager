package com.naveenapps.expensemanager.feature.analysis

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmChipVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.feature.filter.FilterView

@Composable
fun AnalysisScreen(onOpenAi: () -> Unit = {}) {
    AnalysisScreenScaffoldView(onOpenAi)
}

@Composable
private fun AnalysisScreenScaffoldView(onOpenAi: () -> Unit) {
    EmScaffold(
        topBar = {
            EmTopBar(
                title = stringResource(R.string.analysis),
                actions = {
                    EmChip(
                        label = stringResource(R.string.open_ai_insights),
                        onClick = onOpenAi,
                        variant = EmChipVariant.Suggestion,
                    )
                },
            )
        },
    ) { innerPadding ->
        AnalysisScreenContent(
            modifier = Modifier
                .padding(top = innerPadding.calculateTopPadding())
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
private fun AnalysisScreenContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        FilterView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = EmTheme.spacing.sm),
        )
        AnalysisGraphScreen()
    }
}

@Preview
@Composable
fun AnalysisScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AnalysisScreen()
    }
}
