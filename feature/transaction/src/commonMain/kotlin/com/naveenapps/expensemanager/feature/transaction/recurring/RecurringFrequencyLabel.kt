package com.naveenapps.expensemanager.feature.transaction.recurring

import com.naveenapps.expensemanager.core.model.RecurringFrequency
import com.naveenapps.expensemanager.feature.transaction.resources.Res
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_daily
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_monthly
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_weekly
import com.naveenapps.expensemanager.feature.transaction.resources.repeat_yearly
import org.jetbrains.compose.resources.StringResource

val RecurringFrequency.label: StringResource
    get() = when (this) {
        RecurringFrequency.DAILY -> Res.string.repeat_daily
        RecurringFrequency.WEEKLY -> Res.string.repeat_weekly
        RecurringFrequency.MONTHLY -> Res.string.repeat_monthly
        RecurringFrequency.YEARLY -> Res.string.repeat_yearly
    }
