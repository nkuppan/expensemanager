package com.naveenapps.expensemanager.core.model

import kotlin.test.Test
import kotlin.test.assertEquals

class TagTest {

    @Test
    fun aNameIsStoredWithoutTheHashAndExtraSpaces() {
        assertEquals("Goa trip", "  #Goa   trip ".toTagName())
        assertEquals("trip", "##trip".toTagName())
        assertEquals("C#", "C#".toTagName())
    }

    @Test
    fun onlySpacesOrHashesIsNoName() {
        assertEquals("", "   ".toTagName())
        assertEquals("", " # ".toTagName())
    }

    @Test
    fun aLongNameIsCut() {
        assertEquals(TAG_NAME_MAX_LENGTH, "a".repeat(80).toTagName().length)
    }
}
