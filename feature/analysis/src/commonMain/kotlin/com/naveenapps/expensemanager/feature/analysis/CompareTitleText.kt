package com.naveenapps.expensemanager.feature.analysis

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.feature.analysis.resources.Res as AnalysisRes
import com.naveenapps.expensemanager.feature.analysis.resources.compare_title_custom
import com.naveenapps.expensemanager.feature.analysis.resources.compare_title_day
import com.naveenapps.expensemanager.feature.analysis.resources.compare_title_month
import com.naveenapps.expensemanager.feature.analysis.resources.compare_title_week
import com.naveenapps.expensemanager.feature.analysis.resources.compare_title_year
import org.jetbrains.compose.resources.stringResource

@Composable
fun CompareTitle.text(): String = stringResource(
    when (this) {
        CompareTitle.DAY -> AnalysisRes.string.compare_title_day
        CompareTitle.WEEK -> AnalysisRes.string.compare_title_week
        CompareTitle.MONTH -> AnalysisRes.string.compare_title_month
        CompareTitle.YEAR -> AnalysisRes.string.compare_title_year
        CompareTitle.CUSTOM -> AnalysisRes.string.compare_title_custom
    },
)
