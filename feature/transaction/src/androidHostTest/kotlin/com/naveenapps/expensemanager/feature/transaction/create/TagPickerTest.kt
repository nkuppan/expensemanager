package com.naveenapps.expensemanager.feature.transaction.create

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.model.Tag
import kotlin.time.Clock
import org.junit.Test

/** What the tag sheet lists and offers to create for what's typed. */
class TagPickerTest {

    private val tags = listOf(tag("Goa trip"), tag("Office"))

    @Test
    fun `a blank search lists every tag and creates nothing`() {
        assertThat(tags.matching("  ")).isEqualTo(tags)
        assertThat(tags.newTagName("  ")).isNull()
        assertThat(tags.newTagName("#")).isNull()
    }

    @Test
    fun `part of a name narrows the list and can still become a new tag`() {
        assertThat(tags.matching("#TRIP").map { it.name }).containsExactly("Goa trip")
        assertThat(tags.newTagName("#trip ")).isEqualTo("trip")
    }

    @Test
    fun `an existing name in another case is not offered as new`() {
        assertThat(tags.newTagName("goa TRIP")).isNull()
    }

    private fun tag(name: String) = Tag(id = name, name = name, createdOn = Clock.System.now(), updatedOn = Clock.System.now())
}
