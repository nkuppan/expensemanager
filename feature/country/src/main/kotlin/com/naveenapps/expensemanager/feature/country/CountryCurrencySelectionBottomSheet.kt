package com.naveenapps.expensemanager.feature.country

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.naveenapps.expensemanager.core.designsystem.em.EmModalSheet
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import org.koin.androidx.compose.koinViewModel

/**
 * @param message optional explanation shown above the list, for pickers whose purpose isn't
 * obvious from context (e.g. "which currency is this backup in?").
 */
@Composable
fun CountryCurrencySelectionBottomSheet(
    modifier: Modifier = Modifier,
    message: String? = null,
    onEvent: (CountrySelectionEvent) -> Unit,
    countryListViewModel: CountryListViewModel = koinViewModel(),
) {
    EmModalSheet(
        onDismissRequest = {
            onEvent.invoke(CountrySelectionEvent.Dismiss)
        },
    ) {
        Column {
            if (message != null) {
                EmText(
                    modifier = Modifier.padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
                    text = message,
                )
            }
            CountryCurrencyListAndSearchView(
                modifier = modifier,
                viewModel = countryListViewModel,
                onEvent = onEvent,
            )
        }
    }
}
