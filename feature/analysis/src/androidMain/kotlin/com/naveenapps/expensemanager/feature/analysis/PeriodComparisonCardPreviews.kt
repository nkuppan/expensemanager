package com.naveenapps.expensemanager.feature.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.naveenapps.expensemanager.core.designsystem.em.EmAmountText
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmIcon
import com.naveenapps.expensemanager.core.designsystem.em.EmPreviews
import com.naveenapps.expensemanager.core.designsystem.em.EmSectionHeader
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextColor
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.naveenapps.expensemanager.core.designsystem.theme.tint
import com.naveenapps.expensemanager.core.designsystem.ui.components.SmallIconAndBackgroundView
import com.naveenapps.expensemanager.core.designsystem.ui.utils.displayName
import com.naveenapps.expensemanager.core.designsystem.ui.utils.getExpenseColor
import com.naveenapps.expensemanager.core.designsystem.ui.utils.getIncomeColor
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.feature.analysis.resources.Res as AnalysisRes
import com.naveenapps.expensemanager.feature.analysis.resources.compare_title_month
import kotlin.time.Clock

@EmPreviews
@Composable
private fun PeriodComparisonCardPreview() {
    val food = Category(
        id = "1",
        name = "Food",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(name = "restaurant", backgroundColor = "#F44336"),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
    )
    ExpenseManagerPreviewTheme(padding = 16.dp) {
        PeriodComparisonCard(
            comparison = PeriodComparisonUi(
                title = CompareTitle.MONTH,
                periodsLabel = "1–3 Oct vs 1–3 Sep",
                expense = ComparisonMetricUi("₹4,200", "₹3,750", 0.12),
                income = ComparisonMetricUi("₹25,000", "₹25,000", 0.0),
                categoryChanges = listOf(
                    CategoryChangeUi(food, "₹1,800", "₹1,200", "+₹600", isIncrease = true),
                    CategoryChangeUi(food.copy(id = "2", name = "Travel"), "₹200", "₹950", "−₹750", isIncrease = false),
                ),
            ),
        )
    }
}
