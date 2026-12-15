package com.naveenapps.expensemanager.feature.transaction.create

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

/**
 * New transaction ids keep the form `UUID.randomUUID().toString()` wrote before the form moved to
 * shared code (OpenSpec change make-transaction-form-multiplatform, design D4): 36 lowercase
 * characters, random version 4, IETF variant.
 */
class UuidFormatTest {

    private val uuidV4 = Regex("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$")

    @Test
    fun newIdsKeepTheirForm() {
        repeat(1_000) {
            val id = Uuid.random().toString()
            assertTrue(uuidV4.matches(id), id)
        }
    }
}
