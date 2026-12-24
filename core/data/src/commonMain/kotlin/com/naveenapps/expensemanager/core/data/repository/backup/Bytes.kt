package com.naveenapps.expensemanager.core.data.repository.backup

// Byte helpers for the backup format (OpenSpec change make-backup-format-multiplatform), in place
// of java.nio.ByteBuffer: the cipher layouts are big-endian, zip is little-endian.

internal fun ByteArray.startsWith(prefix: ByteArray): Boolean = size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

internal fun ByteArray.int32BigEndian(offset: Int): Int = ((this[offset].toInt() and 0xFF) shl 24) or
    ((this[offset + 1].toInt() and 0xFF) shl 16) or
    ((this[offset + 2].toInt() and 0xFF) shl 8) or
    (this[offset + 3].toInt() and 0xFF)

internal fun Int.toBigEndianBytes(): ByteArray = byteArrayOf((this ushr 24).toByte(), (this ushr 16).toByte(), (this ushr 8).toByte(), toByte())

internal fun ByteArray.uint16LittleEndian(offset: Int): Int = (this[offset].toInt() and 0xFF) or ((this[offset + 1].toInt() and 0xFF) shl 8)

internal fun ByteArray.uint32LittleEndian(offset: Int): Long = (uint16LittleEndian(offset).toLong()) or (uint16LittleEndian(offset + 2).toLong() shl 16)

/** A growable byte buffer for writing zips. */
internal class ByteSink {
    private var buffer = ByteArray(8192)
    var size = 0
        private set

    private fun ensure(extra: Int) {
        if (size + extra > buffer.size) buffer = buffer.copyOf(maxOf(buffer.size * 2, size + extra))
    }

    fun uint16(value: Int) {
        require(value in 0..0xFFFF) { "Value $value doesn't fit 16 bits" }
        ensure(2)
        buffer[size++] = value.toByte()
        buffer[size++] = (value ushr 8).toByte()
    }

    fun uint32(value: Long) {
        require(value in 0..0xFFFF_FFFFL) { "Value $value doesn't fit 32 bits" }
        ensure(4)
        for (shift in 0 until 32 step 8) buffer[size++] = (value ushr shift).toByte()
    }

    fun bytes(value: ByteArray) {
        ensure(value.size)
        value.copyInto(buffer, size)
        size += value.size
    }

    fun toByteArray(): ByteArray = buffer.copyOf(size)
}

private val SQLITE_HEADER = "SQLite format 3\u0000".encodeToByteArray()

internal fun ByteArray.isSqliteDatabase(): Boolean = size >= 100 && startsWith(SQLITE_HEADER)

/** PRAGMA user_version, which Room uses as the schema version (header offset 60, big-endian). */
internal fun ByteArray.sqliteUserVersion(): Int = int32BigEndian(60)
