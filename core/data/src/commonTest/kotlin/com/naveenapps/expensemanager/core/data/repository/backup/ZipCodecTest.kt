package com.naveenapps.expensemanager.core.data.repository.backup

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ZipCodecTest {

    private val entries = listOf(
        "database.sqlite3" to BackupFixtureData.database,
        "files/category_images/empty.png" to ByteArray(0),
        "files/account_images/ü.jpg" to ByteArray(70_000) { (it % 7).toByte() },
    )

    @Test
    fun entriesRoundTripInOrder() {
        val zip = ZipCodec.write(entries)
        assertTrue(ZipCodec.isZip(zip))

        val read = ZipCodec.read(zip)

        assertEquals(entries.map { it.first }, read.map { it.first })
        entries.zip(read).forEach { (expected, actual) -> assertContentEquals(expected.second, actual.second, expected.first) }
    }

    @Test
    fun theSameInputGivesTheSameBytes() {
        assertContentEquals(ZipCodec.write(entries), ZipCodec.write(entries))
    }

    @Test
    fun aCorruptedEntryFailsItsCrcOrInflate() {
        val zip = ZipCodec.write(listOf("files/category_images/a.png" to ByteArray(4000) { it.toByte() }))
        zip[60] = (zip[60] + 1).toByte()
        assertFailsWith<IllegalArgumentException> { ZipCodec.read(zip) }
    }

    @Test
    fun aTruncatedZipIsRejected() {
        val zip = ZipCodec.write(entries)
        assertFailsWith<IllegalArgumentException> { ZipCodec.read(zip.copyOf(zip.size - 10)) }
        assertFailsWith<IllegalArgumentException> { ZipCodec.read(ByteArray(0)) }
    }

    @Test
    fun crc32MatchesTheKnownValue() {
        // The standard check value for "123456789".
        assertEquals(0xCBF43926L, Crc32.of("123456789".encodeToByteArray()))
    }
}
