package com.naveenapps.expensemanager.feature.transaction.numberpad

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmModalSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.feature.transaction.resources.Res
import com.naveenapps.expensemanager.feature.transaction.resources.backspace
import com.naveenapps.expensemanager.feature.transaction.resources.clear
import com.naveenapps.expensemanager.feature.transaction.resources.done
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The calculator keypad as a bottom sheet (OpenSpec change match-transaction-form-to-board): the
 * expression and the result on the right, then a 4-column grid, 7-8-9 on top as on a calculator,
 * with C, backspace and a wide Done in the last row. Dismissing the sheet keeps the old amount.
 */
@Composable
fun NumberPadDialogView(
    onConfirm: ((String?) -> Unit),
    initialAmount: Double? = null,
    header: (@Composable () -> Unit)? = null,
    currencySymbol: String? = null,
    symbolAfterAmount: Boolean = false,
    viewModel: NumberPadViewModel = koinViewModel(),
) {
    // The keypad's ViewModel outlives the sheet, so seed it on every open: editing starts
    // from the transaction's amount instead of a blank (or a previous session's) value.
    LaunchedEffect(Unit) { viewModel.setInitialAmount(initialAmount) }

    val calculatedAmount by viewModel.calculatedAmount.collectAsStateWithLifecycle()
    val calculatedAmountString by viewModel.calculatedAmountString.collectAsStateWithLifecycle()

    NumberPadDialog(
        onConfirm = onConfirm,
        onChange = viewModel::appendString,
        calculatedAmount = calculatedAmount,
        calculatedAmountString = calculatedAmountString,
        clear = viewModel::clearAmount,
        header = header,
        currencySymbol = currencySymbol,
        symbolAfterAmount = symbolAfterAmount,
    )
}

@Composable
internal fun NumberPadDialog(
    onConfirm: (String?) -> Unit,
    onChange: (String) -> Unit,
    clear: () -> Unit,
    calculatedAmount: String,
    calculatedAmountString: String,
    header: (@Composable () -> Unit)? = null,
    currencySymbol: String? = null,
    symbolAfterAmount: Boolean = false,
) {
    // Swiping the sheet away or tapping outside keeps the existing amount (null).
    EmModalSheet(onDismissRequest = { onConfirm.invoke(null) }) {
        // Optional content above the keypad.
        header?.invoke()
        NumberPadScreenView(
            modifier = Modifier.padding(bottom = EmTheme.spacing.sm),
            value = calculatedAmount.withoutZeroCents().let { shown ->
                when {
                    currencySymbol == null -> shown
                    symbolAfterAmount -> "$shown $currencySymbol"
                    else -> "$currencySymbol$shown"
                }
            },
            amountString = calculatedAmountString,
            onChange = onChange,
            confirm = { onConfirm.invoke(calculatedAmount) },
            clear = clear,
        )
    }
}

@Composable
internal fun NumberPadScreenView(
    modifier: Modifier = Modifier,
    value: String = "0.0",
    amountString: String = "",
    onChange: ((String) -> Unit),
    confirm: (() -> Unit),
    clear: (() -> Unit),
) {
    // 64 dp keys on every screen (decided 15 Dec): big enough to tap, and the sheet still fits
    // small phones without cutting off Done.
    val keyHeight = KEY_HEIGHT.dp
    Column(modifier = modifier) {
        // The expression (small) over the result (large), both on the right.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = EmTheme.spacing.xl,
                    end = EmTheme.spacing.xl,
                    top = EmTheme.spacing.xs,
                    bottom = EmTheme.spacing.sm,
                ),
            horizontalAlignment = Alignment.End,
        ) {
            EmText(
                text = amountString,
                modifier = Modifier.fillMaxWidth(),
                role = EmTextRole.Supporting,
                color = EmTextColor.Supporting,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            EmText(
                text = value,
                modifier = Modifier.fillMaxWidth(),
                role = EmTextRole.Calculator,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        val rows = listOf(
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("00", "0", ".", "+"),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
                ) {
                    row.forEach { key ->
                        NumberPadKey(
                            height = keyHeight,
                            kind = if (key in OPERATORS) NumberPadKeyKind.Operator else NumberPadKeyKind.Digit,
                            onClick = { onChange.invoke(key) },
                            modifier = Modifier.weight(1f),
                        ) {
                            EmText(
                                text = key,
                                role = EmTextRole.ScreenTitle,
                                color = if (key in OPERATORS) EmTextColor.OnPrimaryContainer else EmTextColor.Default,
                            )
                        }
                    }
                }
            }
            // C, backspace, and Done across two columns.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                val clearLabel = stringResource(Res.string.clear)
                NumberPadKey(
                    height = keyHeight,
                    kind = NumberPadKeyKind.Operator,
                    onClick = clear,
                    modifier = Modifier.weight(1f).semantics { contentDescription = clearLabel },
                ) {
                    EmText(text = "C", role = EmTextRole.ScreenTitle, color = EmTextColor.OnPrimaryContainer)
                }
                val backspaceLabel = stringResource(Res.string.backspace)
                NumberPadKey(
                    height = keyHeight,
                    kind = NumberPadKeyKind.Operator,
                    onClick = { onChange.invoke("") },
                    modifier = Modifier.weight(1f),
                ) {
                    EmIcon(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = backspaceLabel,
                        tint = EmTheme.colors.scheme.onPrimaryContainer,
                    )
                }
                NumberPadKey(
                    height = keyHeight,
                    kind = NumberPadKeyKind.Done,
                    onClick = confirm,
                    modifier = Modifier.weight(2f),
                ) {
                    EmText(
                        text = stringResource(Res.string.done),
                        role = EmTextRole.ItemTitle,
                        color = EmTextColor.OnPrimary,
                    )
                }
            }
        }
    }
}

private enum class NumberPadKeyKind { Digit, Operator, Done }

@Composable
private fun NumberPadKey(
    height: Dp,
    kind: NumberPadKeyKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scheme = EmTheme.colors.scheme
    val background: Color = when (kind) {
        NumberPadKeyKind.Digit -> scheme.surfaceContainerHigh
        NumberPadKeyKind.Operator -> scheme.primaryContainer
        NumberPadKeyKind.Done -> scheme.primary
    }
    Box(
        modifier = modifier
            .height(height)
            .clip(EmTheme.shapes.lg)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private val OPERATORS = setOf("/", "*", "-", "+")

/** "640.00" → "640", "640,00" → "640" (the keypad's text follows the locale); "12.50" stays. */
internal fun String.withoutZeroCents(): String = replace(Regex("[.,]00$"), "")
private const val KEY_HEIGHT = 64
