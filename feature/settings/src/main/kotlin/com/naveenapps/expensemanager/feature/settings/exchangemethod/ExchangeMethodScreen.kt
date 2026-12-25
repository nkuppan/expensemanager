package com.naveenapps.expensemanager.feature.settings.exchangemethod

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountField
import com.naveenapps.expensemanager.core.designsystem.em.EmBottomSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmRadio
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextField
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.model.ExchangeMethod
import com.naveenapps.expensemanager.core.model.StaticExchangeRate
import com.naveenapps.expensemanager.feature.settings.R
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ExchangeMethodScreen(
    viewModel: ExchangeMethodViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    ExchangeMethodScreenContent(
        state = state,
        onAction = viewModel::processAction,
    )
}

@Composable
private fun ExchangeMethodScreenContent(
    state: ExchangeMethodState,
    onAction: (ExchangeMethodAction) -> Unit,
) {
    state.editor?.let { editor ->
        StaticRateEditorSheet(
            editor = editor,
            currencyCodes = state.currencyCodes,
            onAction = onAction,
        )
    }

    EmScaffold(
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = { onAction.invoke(ExchangeMethodAction.ClosePage) },
                title = stringResource(R.string.exchange_method),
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
                text = stringResource(R.string.exchange_method_description),
                role = EmTextRole.Body,
                color = EmTextColor.Supporting,
            )

            EmCard {
                MethodOption(
                    selected = state.method == ExchangeMethod.API,
                    title = stringResource(R.string.exchange_method_api),
                    description = stringResource(R.string.exchange_method_api_description),
                    onClick = { onAction(ExchangeMethodAction.SelectMethod(ExchangeMethod.API)) },
                )
                EmDivider()
                MethodOption(
                    selected = state.method == ExchangeMethod.STATIC,
                    title = stringResource(R.string.exchange_method_static),
                    description = stringResource(R.string.exchange_method_static_description),
                    onClick = { onAction(ExchangeMethodAction.SelectMethod(ExchangeMethod.STATIC)) },
                )
                EmDivider()
                MethodOption(
                    selected = state.method == ExchangeMethod.DISABLED,
                    title = stringResource(R.string.exchange_method_disabled),
                    description = stringResource(R.string.exchange_method_disabled_description),
                    onClick = {
                        onAction(ExchangeMethodAction.SelectMethod(ExchangeMethod.DISABLED))
                    },
                )
            }

            when (state.method) {
                ExchangeMethod.API -> ApiProviderCard(state.apiProvider, onAction)
                ExchangeMethod.STATIC -> StaticRatesCard(state.staticRates, onAction)
                ExchangeMethod.DISABLED -> Unit
            }

            Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
        }
    }
}

@Composable
private fun MethodOption(
    selected: Boolean,
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = EmTheme.spacing.sm, vertical = EmTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmRadio(selected = selected, onClick = onClick)
        Column(modifier = Modifier.padding(start = EmTheme.spacing.xs, end = EmTheme.spacing.sm)) {
            EmText(
                text = title,
                role = EmTextRole.ItemTitle,
            )
            EmText(
                text = description,
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
            )
        }
    }
}

@Composable
private fun ApiProviderCard(
    apiProvider: String?,
    onAction: (ExchangeMethodAction) -> Unit,
) {
    EmCard {
        Column(
            modifier = Modifier.padding(EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
        ) {
            EmText(
                text = if (apiProvider != null) {
                    stringResource(R.string.exchange_method_provider, apiProvider)
                } else {
                    stringResource(R.string.exchange_method_no_provider)
                },
                role = EmTextRole.Body,
            )
            EmButton(
                text = stringResource(R.string.exchange_method_configure_provider),
                onClick = { onAction(ExchangeMethodAction.OpenApiProfile) },
                variant = EmButtonVariant.Secondary,
            )
        }
    }
}

@Composable
private fun StaticRatesCard(
    rates: List<StaticExchangeRate>,
    onAction: (ExchangeMethodAction) -> Unit,
) {
    EmCard {
        Column(modifier = Modifier.padding(vertical = EmTheme.spacing.sm)) {
            if (rates.isEmpty()) {
                EmText(
                    modifier = Modifier.padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
                    text = stringResource(R.string.exchange_method_no_pairs),
                    role = EmTextRole.Body,
                    color = EmTextColor.Supporting,
                )
            }
            rates.forEach { rate ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAction(ExchangeMethodAction.EditStaticRate(rate)) }
                        .padding(start = EmTheme.spacing.lg, end = EmTheme.spacing.xs, top = EmTheme.spacing.sm, bottom = EmTheme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EmText(
                            text = "1 ${rate.baseCode} → ${rate.quoteCode}",
                            role = EmTextRole.ItemTitle,
                        )
                        EmText(
                            text = stringResource(
                                R.string.exchange_method_buy_sell,
                                rate.buy.toDisplayRate(),
                                rate.sell.toDisplayRate(),
                            ),
                            role = EmTextRole.Supporting,
                            color = EmTextColor.Supporting,
                        )
                    }
                    EmIconButton(
                        icon = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.exchange_method_delete_pair),
                        onClick = { onAction(ExchangeMethodAction.DeleteStaticRate(rate)) },
                    )
                }
            }
            EmButton(
                text = stringResource(R.string.exchange_method_add_pair),
                onClick = { onAction(ExchangeMethodAction.AddStaticRate) },
                modifier = Modifier.padding(horizontal = EmTheme.spacing.sm),
                variant = EmButtonVariant.Tertiary,
            )
        }
    }
}

@Composable
private fun StaticRateEditorSheet(
    editor: StaticRateEditorState,
    currencyCodes: List<String>,
    onAction: (ExchangeMethodAction) -> Unit,
) {
    EmBottomSheet(
        onDismissRequest = { onAction(ExchangeMethodAction.DismissEditor) },
        title = stringResource(
            if (editor.original != null) {
                R.string.exchange_method_edit_pair
            } else {
                R.string.exchange_method_add_pair
            },
        ),
        actions = {
            EmButton(
                text = stringResource(R.string.exchange_method_cancel),
                onClick = { onAction(ExchangeMethodAction.DismissEditor) },
                modifier = Modifier.weight(1f),
                variant = EmButtonVariant.Secondary,
            )
            EmButton(
                text = stringResource(R.string.exchange_method_save),
                onClick = { onAction(ExchangeMethodAction.SaveEditor) },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        CurrencyCodeField(
            label = stringResource(R.string.exchange_method_base_currency),
            code = editor.baseCode,
            currencyCodes = currencyCodes,
            onChange = { onAction(ExchangeMethodAction.ChangeEditorBase(it)) },
        )
        CurrencyCodeField(
            label = stringResource(R.string.exchange_method_quote_currency),
            code = editor.quoteCode,
            currencyCodes = currencyCodes,
            onChange = { onAction(ExchangeMethodAction.ChangeEditorQuote(it)) },
        )
        EmAmountField(
            modifier = Modifier.fillMaxWidth(),
            value = editor.buyText,
            onValueChange = { onAction(ExchangeMethodAction.ChangeEditorBuy(it)) },
            label = stringResource(R.string.exchange_method_buy_label, editor.baseCode, editor.quoteCode),
        )
        EmAmountField(
            modifier = Modifier.fillMaxWidth(),
            value = editor.sellText,
            onValueChange = { onAction(ExchangeMethodAction.ChangeEditorSell(it)) },
            label = stringResource(R.string.exchange_method_sell_label, editor.baseCode, editor.quoteCode),
        )
        editor.errorMessage?.let {
            EmText(text = it, role = EmTextRole.Supporting, color = EmTextColor.Error)
        }
    }
}

/** A currency code: typed freely, or picked from the currencies the app already uses. */
@Composable
private fun CurrencyCodeField(
    label: String,
    code: String,
    currencyCodes: List<String>,
    onChange: (String) -> Unit,
) {
    Column {
        EmTextField(
            modifier = Modifier.fillMaxWidth(),
            value = code,
            onValueChange = { onChange(it.take(3).uppercase()) },
            label = label,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm)) {
            currencyCodes.forEach { option ->
                EmChip(
                    label = option,
                    selected = option == code,
                    onClick = { onChange(option) },
                )
            }
        }
    }
}

private fun Double.toDisplayRate(): String = if (this == toLong().toDouble()) toLong().toString() else toString()

@Preview
@Composable
private fun ExchangeMethodScreenPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        ExchangeMethodScreenContent(
            state = ExchangeMethodState(
                method = ExchangeMethod.STATIC,
                staticRates = listOf(StaticExchangeRate("USD", "SYP", 138.0, 140.0)),
                currencyCodes = listOf("SYP", "USD"),
            ),
            onAction = {},
        )
    }
}
