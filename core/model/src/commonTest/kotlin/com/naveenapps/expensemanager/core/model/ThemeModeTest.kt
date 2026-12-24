package com.naveenapps.expensemanager.core.model

import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeModeTest {

    /** The numbers are AppCompatDelegate's MODE_NIGHT_* constants, which saved settings hold. */
    @Test
    fun storedValuesAreTheOnesSavedSettingsHold() {
        assertEquals(-1, ThemeMode.SYSTEM.storedValue) // MODE_NIGHT_FOLLOW_SYSTEM
        assertEquals(1, ThemeMode.LIGHT.storedValue) // MODE_NIGHT_NO
        assertEquals(2, ThemeMode.DARK.storedValue) // MODE_NIGHT_YES
        assertEquals(3, ThemeMode.BATTERY_SAVER.storedValue) // MODE_NIGHT_AUTO_BATTERY
    }

    @Test
    fun everyModeRoundTripsThroughItsStoredValue() {
        ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromStored(it.storedValue)) }
    }

    @Test
    fun anUnknownStoredValueFollowsTheSystem() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStored(0))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStored(99))
    }
}
