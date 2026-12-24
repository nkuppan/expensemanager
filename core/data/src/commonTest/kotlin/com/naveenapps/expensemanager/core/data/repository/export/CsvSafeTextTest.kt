package com.naveenapps.expensemanager.core.data.repository.export

import kotlin.test.Test
import kotlin.test.assertEquals

class CsvSafeTextTest {

    @Test
    fun formulaLikeTextIsNeutralised() {
        assertEquals("'=HYPERLINK(\"http://x\")", "=HYPERLINK(\"http://x\")".toCsvSafeText())
        assertEquals("'+1", "+1".toCsvSafeText())
        assertEquals("'-2", "-2".toCsvSafeText())
        assertEquals("'@SUM(A1)", "@SUM(A1)".toCsvSafeText())
        assertEquals("'\tx", "\tx".toCsvSafeText())
        assertEquals("'\rx", "\rx".toCsvSafeText())
    }

    @Test
    fun ordinaryTextIsUnchanged() {
        assertEquals("Groceries, weekly", "Groceries, weekly".toCsvSafeText())
        assertEquals("", "".toCsvSafeText())
    }
}
