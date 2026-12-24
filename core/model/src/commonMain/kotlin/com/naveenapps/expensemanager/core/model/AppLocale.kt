package com.naveenapps.expensemanager.core.model

import androidx.compose.runtime.Stable

/** A language the app can be shown in; an empty [tag] means "follow the system". */
@Stable
data class AppLocale(
    val tag: String,
)
