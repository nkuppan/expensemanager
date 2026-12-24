package com.naveenapps.expensemanager.core.model

import androidx.compose.runtime.Stable

/**
 * How the app picks light or dark. [storedValue] is what the settings file holds and what
 * AppCompat's `MODE_NIGHT_*` constants are (-1, 1, 2, 3): never change it, saved themes read it
 * (`ThemeModeTest` pins the numbers).
 */
enum class ThemeMode(val storedValue: Int) {
    SYSTEM(-1),
    LIGHT(1),
    DARK(2),
    BATTERY_SAVER(3),
    ;

    companion object {
        /** The mode saved as [value]; anything unknown follows the system, as the default does. */
        fun fromStored(value: Int): ThemeMode = entries.find { it.storedValue == value } ?: SYSTEM
    }
}

@Stable
data class Theme(
    val mode: ThemeMode,
)
