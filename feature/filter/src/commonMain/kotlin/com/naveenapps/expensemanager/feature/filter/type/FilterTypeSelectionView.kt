package com.naveenapps.expensemanager.feature.filter.type

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmButton
import com.naveenapps.expensemanager.core.designsystem.em.EmButtonVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmChip
import com.naveenapps.expensemanager.core.designsystem.em.EmChipVariant
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.icons.emIconFor
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.expense
import com.naveenapps.expensemanager.core.designsystem.resources.income
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.ui.utils.displayName
import com.naveenapps.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.AmountTone
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.feature.filter.resources.Res as FilterRes
import com.naveenapps.expensemanager.feature.filter.resources.accounts
import com.naveenapps.expensemanager.feature.filter.resources.apply
import com.naveenapps.expensemanager.feature.filter.resources.categories
import com.naveenapps.expensemanager.feature.filter.resources.clear_all
import com.naveenapps.expensemanager.feature.filter.resources.filter_type_transfer
import com.naveenapps.expensemanager.feature.filter.resources.filters
import com.naveenapps.expensemanager.feature.filter.resources.filters_selected
import com.naveenapps.expensemanager.feature.filter.resources.tags
import com.naveenapps.expensemanager.feature.filter.resources.transaction_type
import kotlin.time.Clock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FilterTypeSelectionView(
    applyChanges: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FilterTypeSelectionViewModel = koinViewModel(),
) {
    ObserveAsEvents(viewModel.event) {
        when (it) {
            FilterTypeEvent.Saved -> applyChanges.invoke()
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    FilterSelectionView(
        modifier = modifier,
        state = state,
        onAction = viewModel::processAction,
    )
}

@Composable
internal fun FilterSelectionView(
    modifier: Modifier,
    state: FilterTypeState,
    onAction: (FilterTypeAction) -> Unit,
) {
    Column(modifier = modifier) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = EmTheme.spacing.lg, end = EmTheme.spacing.sm, top = EmTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmText(
                text = stringResource(FilterRes.string.filters),
                modifier = Modifier.weight(1f),
                role = EmTextRole.SectionTitle,
            )

            val totalSelected = state.selectedCount

            if (totalSelected > 0) {
                EmButton(
                    text = stringResource(FilterRes.string.clear_all),
                    onClick = { onAction.invoke(FilterTypeAction.ClearAll) },
                    variant = EmButtonVariant.Tertiary,
                )
            }
        }

        // weight(fill = false): the list takes only the height it needs, but with many accounts
        // or categories it stops at what's left and scrolls, so the Apply row below always stays
        // on screen. (Measured first without it, the list used all the height and pushed Apply
        // out of the sheet.)
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            // Transaction type
            FilterSectionHeader(
                title = stringResource(FilterRes.string.transaction_type),
                selectedCount = state.selectedTransactionTypes.size,
            )
            FlowRow(
                modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                state.transactionTypes.forEach { type ->
                    val isSelected = state.selectedTransactionTypes.fastAny { it == type }
                    FilterChipView(
                        selected = isSelected,
                        label = type.label(),
                        onSelection = { onAction.invoke(FilterTypeAction.SelectTransactionType(type)) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

            // Accounts
            FilterSectionHeader(
                title = stringResource(FilterRes.string.accounts),
                selectedCount = state.selectedAccounts.size,
            )
            FlowRow(
                modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                state.accounts.forEach { account ->
                    val isSelected = state.selectedAccounts.fastAny { it.id == account.id }
                    FilterChipView(
                        selected = isSelected,
                        label = account.name,
                        iconName = account.storedIcon.name,
                        onSelection = { onAction.invoke(FilterTypeAction.SelectAccount(account)) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

            // Categories
            FilterSectionHeader(
                title = stringResource(FilterRes.string.categories),
                selectedCount = state.selectedCategories.size,
            )
            FlowRow(
                modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
            ) {
                state.categories.forEach { category ->
                    val isSelected = state.selectedCategories.fastAny { it.id == category.id }
                    FilterChipView(
                        selected = isSelected,
                        label = category.displayName(),
                        iconName = category.storedIcon.name,
                        onSelection = { onAction.invoke(FilterTypeAction.SelectCategory(category)) },
                    )
                }
            }

            // Tags — only once the user has some
            if (state.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

                FilterSectionHeader(
                    title = stringResource(FilterRes.string.tags),
                    selectedCount = state.selectedTags.size,
                )
                FlowRow(
                    modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.sm),
                ) {
                    state.tags.forEach { tag ->
                        FilterChipView(
                            selected = state.selectedTags.fastAny { it.id == tag.id },
                            label = "#${tag.name}",
                            onSelection = { onAction.invoke(FilterTypeAction.SelectTag(tag)) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
        }

        // Bottom action
        EmDivider()

        val totalSelected = state.selectedCount

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.md),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (totalSelected > 0) {
                EmText(
                    text = pluralStringResource(
                        resource = FilterRes.plurals.filters_selected,
                        quantity = totalSelected,
                        totalSelected,
                    ),
                    modifier = Modifier.weight(1f),
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Supporting,
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            EmButton(
                text = stringResource(FilterRes.string.apply),
                onClick = { onAction.invoke(FilterTypeAction.SaveChanges) },
                variant = EmButtonVariant.Tertiary,
            )
        }
    }
}

/** Translated chip label; the enum name was shown before ("Income" in every language). */
@Composable
private fun TransactionType.label(): String = when (this) {
    TransactionType.INCOME -> stringResource(Res.string.income)
    TransactionType.EXPENSE -> stringResource(Res.string.expense)
    TransactionType.TRANSFER -> stringResource(FilterRes.string.filter_type_transfer)
}

@Composable
private fun FilterSectionHeader(
    title: String,
    selectedCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmText(
            text = title,
            role = EmTextRole.Label,
            color = EmTextColor.Supporting,
        )
        if (selectedCount > 0) {
            Spacer(modifier = Modifier.width(EmTheme.spacing.sm))
            Box(
                modifier = Modifier
                    .size(EmTheme.icons.md)
                    .clip(EmTheme.shapes.pill)
                    .background(EmTheme.colors.scheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    EmText(
                        text = selectedCount.toString(),
                        role = EmTextRole.Supporting,
                        color = EmTextColor.OnPrimary,
                    )
                }
            }
        }
    }
}

@Composable
fun FilterChipView(
    selected: Boolean,
    label: String,
    iconName: String? = null,
    onSelection: (() -> Unit) = { },
) {
    EmChip(
        label = label,
        selected = selected,
        onClick = onSelection,
        leadingPainter = iconName?.let { painterResource(emIconFor(it)) },
    )
}

/** An applied filter shown above the list; tapping it (or its close icon) removes it. */
@Composable
fun InputChipView(
    label: String,
    selected: Boolean,
    iconName: String? = null,
    onSelection: (() -> Unit) = { },
) {
    EmChip(
        label = label,
        onClick = onSelection,
        variant = EmChipVariant.Input,
        selected = selected,
        leadingPainter = iconName?.let { painterResource(emIconFor(it)) },
        onRemove = onSelection,
    )
}

fun getAccount(index: Int): AccountUiModel = AccountUiModel(
    id = index.toString(),
    name = "Account 1",
    storedIcon = StoredIcon(
        "account_balance",
        "#000000",
    ),
    amount = Amount(0.0, "$ 0.0", currency = null),
    amountTone = AmountTone.POSITIVE,
)

fun getCategory(index: Int): Category = Category(
    id = index.toString(),
    name = "Category $index",
    type = CategoryType.INCOME,
    storedIcon = StoredIcon(
        "account_balance",
        "#000000",
    ),
    createdOn = Clock.System.now(),
    updatedOn = Clock.System.now(),
)
