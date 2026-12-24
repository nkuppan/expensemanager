package com.naveenapps.expensemanager.feature.settings.currencyapi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonSize
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.CurrencyApiPreset
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CurrencyApiProfileScreen(
    viewModel: CurrencyApiProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    CurrencyApiProfileScreenContent(
        state = state,
        onAction = viewModel::processAction,
    )
}

@Composable
private fun CurrencyApiProfileScreenContent(
    state: CurrencyApiProfileState,
    onAction: (CurrencyApiProfileAction) -> Unit,
) {
    EmScaffold(
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = { onAction.invoke(CurrencyApiProfileAction.ClosePage) },
                title = "Currency API Profile",
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

            EmText(
                text = "No payment is handled in-app — paste an API key you already " +
                    "generated on the provider's own platform, if the provider requires one.",
            )

            EmCard {
                Column(modifier = Modifier.padding(EmTheme.spacing.lg)) {
                    EmText(text = "Provider preset")
                    Spacer(modifier = Modifier.height(EmTheme.spacing.sm))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
                    ) {
                        CurrencyApiPreset.entries.forEach { preset ->
                            EmChip(
                                selected = state.preset == preset,
                                onClick = {
                                    onAction.invoke(CurrencyApiProfileAction.SelectPreset(preset))
                                },
                                label = preset.name,
                            )
                        }
                    }
                }
            }

            EmTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.baseUrl,
                onValueChange = { onAction.invoke(CurrencyApiProfileAction.ChangeBaseUrl(it)) },
                label = "Base URL",
            )

            EmTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.apiKey,
                onValueChange = { onAction.invoke(CurrencyApiProfileAction.ChangeApiKey(it)) },
                label = "API key (optional)",
            )

            if (state.errorMessage != null) {
                EmText(text = state.errorMessage, role = EmTextRole.Supporting, color = EmTextColor.Error)
            }

            EmButton(
                text = "Save",
                onClick = { onAction.invoke(CurrencyApiProfileAction.Save) },
                modifier = Modifier.fillMaxWidth(),
                size = EmButtonSize.Large,
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
        }
    }
}

@Preview
@Composable
private fun CurrencyApiProfileScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        CurrencyApiProfileScreenContent(
            state = CurrencyApiProfileState(),
            onAction = {},
        )
    }
}
