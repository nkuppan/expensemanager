package com.naveenapps.expensemanager.core.designsystem.components

import com.naveenapps.expensemanager.core.designsystem.ui.components.labelledSlices
import org.junit.Assert.assertEquals
import org.junit.Test

class PieChartLabelsTest {

    private fun labelled(vararg values: Float) = labelledSlices(
        values = values.toList(),
        names = values.indices.map { "Category $it" },
        labelRadius = 84f,
        labelHeight = 16f,
    )

    @Test
    fun smallSlicesThatAreFarApartKeepTheirNames() {
        // The two 4% slices sit on different sides of the ring.
        assertEquals(setOf(0, 1, 2, 3), labelled(46f, 4f, 46f, 4f))
    }

    @Test
    fun ofCrowdedSlicesTheBiggerKeepsItsName() {
        // Three thin neighbours just before 12 o'clock: only the biggest of them is named.
        assertEquals(setOf(0, 1), labelled(94f, 3f, 2f, 1f))
    }

    @Test
    fun theHiddenSliverIsNeverNamed() {
        assertEquals(
            setOf(0),
            labelledSlices(listOf(100f, 0.01f), listOf("Food", ""), labelRadius = 84f, labelHeight = 16f),
        )
    }
}
