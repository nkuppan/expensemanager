package com.naveenapps.expensemanager.feature.filter

import com.naveenapps.expensemanager.core.common.utils.DateRangeText
import com.naveenapps.expensemanager.core.model.DateRangeModel

actual fun dateRangeDescription(range: DateRangeModel): String = DateRangeText.description(range)
