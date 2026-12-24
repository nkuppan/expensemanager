package com.naveenapps.expensemanager.feature.category.transaction

import com.naveenapps.expensemanager.core.common.utils.toPercentString

internal actual fun Float.toPercentLabel(): String = toPercentString()
