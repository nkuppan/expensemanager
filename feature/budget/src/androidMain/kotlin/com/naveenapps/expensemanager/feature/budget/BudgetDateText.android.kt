package com.naveenapps.expensemanager.feature.budget

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import com.naveenapps.expensemanager.core.common.utils.toPercentString
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toJavaLocalDate

@Composable
internal actual fun rememberMonthYearFormatter(): (LocalDate) -> String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        val format = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "MMMMyyyy"), locale)
        val formatter: (LocalDate) -> String = { date ->
            format.format(date.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds())
        }
        formatter
    }
}

@Composable
internal actual fun rememberMonthNameFormatter(): (LocalDate) -> String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        val formatter: (LocalDate) -> String = { date ->
            date.toJavaLocalDate().format(DateTimeFormatter.ofPattern("LLLL", locale))
        }
        formatter
    }
}

internal actual fun Float.toPercentLabel(): String = toPercentString()
