package com.naveenapps.expensemanager.core.data.repository.backup

/** Raw deflate (no zlib header), per platform: java.util.zip on Android, zlib on iOS. */
internal expect object RawDeflate {
    fun deflate(data: ByteArray): ByteArray

    /** Throws IllegalArgumentException unless [data] inflates to exactly [expectedSize] bytes. */
    fun inflate(data: ByteArray, expectedSize: Int): ByteArray
}

/**
 * The minimal zip the backups need (OpenSpec change make-backup-format-multiplatform, design D3).
 * Writes deflated entries with their sizes and CRC-32 in the local headers (no data descriptor)
 * and a fixed 1980-01-01 timestamp, then the central directory. Reads through the central
 * directory, so archives java.util.zip.ZipOutputStream wrote (sizes in a data descriptor) read too;
 * stored and deflated entries, every CRC checked. ZIP64, encryption and anything inconsistent are
 * rejected with IllegalArgumentException.
 */
internal object ZipCodec {
    private const val LOCAL_HEADER = 0x04034b50L
    private const val CENTRAL_HEADER = 0x02014b50L
    private const val END_OF_CENTRAL_DIRECTORY = 0x06054b50L
    private const val VERSION = 20
    private const val UTF8_NAMES = 0x0800
    private const val ENCRYPTED = 0x0001
    private const val STORED = 0
    private const val DEFLATED = 8
    private const val DOS_DATE_1980_01_01 = (1 shl 5) or 1
    private const val END_OF_CENTRAL_DIRECTORY_SIZE = 22
    private const val MAX_COMMENT = 0xFFFF
    private const val MAX_ENTRY_SIZE = 512L * 1024 * 1024

    fun isZip(bytes: ByteArray): Boolean = bytes.size > 4 && bytes.uint32LittleEndian(0) == LOCAL_HEADER

    fun write(entries: List<Pair<String, ByteArray>>): ByteArray {
        require(entries.size <= 0xFFFF) { "Too many entries" }
        val out = ByteSink()
        val central = ByteSink()
        entries.forEach { (name, data) ->
            val nameBytes = name.encodeToByteArray()
            val compressed = RawDeflate.deflate(data)
            val crc = Crc32.of(data)
            val offset = out.size.toLong()
            out.uint32(LOCAL_HEADER)
            out.uint16(VERSION)
            out.uint16(UTF8_NAMES)
            out.uint16(DEFLATED)
            out.uint16(0) // time
            out.uint16(DOS_DATE_1980_01_01)
            out.uint32(crc)
            out.uint32(compressed.size.toLong())
            out.uint32(data.size.toLong())
            out.uint16(nameBytes.size)
            out.uint16(0) // extra field
            out.bytes(nameBytes)
            out.bytes(compressed)

            central.uint32(CENTRAL_HEADER)
            central.uint16(VERSION) // made by
            central.uint16(VERSION) // needed
            central.uint16(UTF8_NAMES)
            central.uint16(DEFLATED)
            central.uint16(0)
            central.uint16(DOS_DATE_1980_01_01)
            central.uint32(crc)
            central.uint32(compressed.size.toLong())
            central.uint32(data.size.toLong())
            central.uint16(nameBytes.size)
            central.uint16(0) // extra field
            central.uint16(0) // comment
            central.uint16(0) // disk
            central.uint16(0) // internal attributes
            central.uint32(0) // external attributes
            central.uint32(offset)
            central.bytes(nameBytes)
        }
        val centralOffset = out.size.toLong()
        val centralBytes = central.toByteArray()
        out.bytes(centralBytes)
        out.uint32(END_OF_CENTRAL_DIRECTORY)
        out.uint16(0)
        out.uint16(0)
        out.uint16(entries.size)
        out.uint16(entries.size)
        out.uint32(centralBytes.size.toLong())
        out.uint32(centralOffset)
        out.uint16(0)
        return out.toByteArray()
    }

    fun read(bytes: ByteArray): List<Pair<String, ByteArray>> {
        val end = findEndOfCentralDirectory(bytes)
        val disk = bytes.uint16LittleEndian(end + 4)
        val centralDisk = bytes.uint16LittleEndian(end + 6)
        val entriesOnDisk = bytes.uint16LittleEndian(end + 8)
        val entryCount = bytes.uint16LittleEndian(end + 10)
        val centralSize = bytes.uint32LittleEndian(end + 12)
        val centralOffset = bytes.uint32LittleEndian(end + 16)
        require(entryCount != 0xFFFF && centralSize != 0xFFFF_FFFFL && centralOffset != 0xFFFF_FFFFL) { "ZIP64 isn't supported" }
        require(disk == 0 && centralDisk == 0 && entriesOnDisk == entryCount) { "Multi-disk zips aren't supported" }
        require(centralOffset + centralSize <= end) { "Central directory out of range" }

        var position = centralOffset.toInt()
        val centralEnd = (centralOffset + centralSize).toInt()
        return List(entryCount) {
            require(position + 46 <= centralEnd && bytes.uint32LittleEndian(position) == CENTRAL_HEADER) { "Bad central directory entry" }
            val flags = bytes.uint16LittleEndian(position + 8)
            val method = bytes.uint16LittleEndian(position + 10)
            val crc = bytes.uint32LittleEndian(position + 16)
            val compressedSize = bytes.uint32LittleEndian(position + 20)
            val size = bytes.uint32LittleEndian(position + 24)
            val nameLength = bytes.uint16LittleEndian(position + 28)
            val extraLength = bytes.uint16LittleEndian(position + 30)
            val commentLength = bytes.uint16LittleEndian(position + 32)
            val localOffset = bytes.uint32LittleEndian(position + 42)
            require(position + 46 + nameLength <= centralEnd) { "Entry name out of range" }
            val name = bytes.decodeToString(position + 46, position + 46 + nameLength)
            position += 46 + nameLength + extraLength + commentLength

            require(flags and ENCRYPTED == 0) { "Encrypted entries aren't supported" }
            require(size <= MAX_ENTRY_SIZE) { "Entry $name is too big" }
            require(localOffset + 30 <= centralOffset && bytes.uint32LittleEndian(localOffset.toInt()) == LOCAL_HEADER) { "Bad local header for $name" }
            val local = localOffset.toInt()
            val dataStart = local + 30 + bytes.uint16LittleEndian(local + 26) + bytes.uint16LittleEndian(local + 28)
            require(dataStart + compressedSize <= centralOffset) { "Entry $name out of range" }
            val compressed = bytes.copyOfRange(dataStart, dataStart + compressedSize.toInt())
            val data = when (method) {
                STORED -> compressed.also { require(compressedSize == size) { "Stored entry $name has two sizes" } }
                DEFLATED -> RawDeflate.inflate(compressed, size.toInt())
                else -> throw IllegalArgumentException("Compression method $method isn't supported")
            }
            require(Crc32.of(data) == crc) { "CRC mismatch in $name" }
            name to data
        }
    }

    private fun findEndOfCentralDirectory(bytes: ByteArray): Int {
        val last = bytes.size - END_OF_CENTRAL_DIRECTORY_SIZE
        val first = maxOf(0, last - MAX_COMMENT)
        for (offset in last downTo first) {
            if (bytes.uint32LittleEndian(offset) == END_OF_CENTRAL_DIRECTORY) return offset
        }
        throw IllegalArgumentException("Not a zip: no end of central directory")
    }
}

/** CRC-32 (IEEE 802.3), as zip uses it. */
internal object Crc32 {
    private val TABLE = LongArray(256) { n ->
        var c = n.toLong()
        repeat(8) { c = if (c and 1L != 0L) 0xEDB88320L xor (c ushr 1) else c ushr 1 }
        c
    }

    fun of(data: ByteArray): Long {
        var crc = 0xFFFF_FFFFL
        for (byte in data) crc = TABLE[((crc xor byte.toLong()) and 0xFF).toInt()] xor (crc ushr 8)
        return crc xor 0xFFFF_FFFFL
    }
}
