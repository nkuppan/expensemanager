package com.naveenapps.expensemanager.core.data.repository.backup

import java.io.ByteArrayOutputStream
import java.util.zip.Deflater
import java.util.zip.Inflater

/** Raw deflate through java.util.zip, at ZipOutputStream's default level (design D3). */
internal actual object RawDeflate {

    actual fun deflate(data: ByteArray): ByteArray {
        val deflater = Deflater(Deflater.DEFAULT_COMPRESSION, true)
        try {
            deflater.setInput(data)
            deflater.finish()
            val output = ByteArrayOutputStream(maxOf(64, data.size / 2))
            val buffer = ByteArray(64 * 1024)
            while (!deflater.finished()) {
                output.write(buffer, 0, deflater.deflate(buffer))
            }
            return output.toByteArray()
        } finally {
            deflater.end()
        }
    }

    actual fun inflate(data: ByteArray, expectedSize: Int): ByteArray {
        val inflater = Inflater(true)
        try {
            // With nowrap, zlib may need one extra "dummy" byte after the stream (Inflater's docs).
            inflater.setInput(data + 0)
            // One byte of room past the expected size, so a longer stream is caught.
            val output = ByteArray(expectedSize + 1)
            var size = 0
            while (!inflater.finished()) {
                val count = inflater.inflate(output, size, output.size - size)
                if (count == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                    throw IllegalArgumentException("Truncated deflate data")
                }
                size += count
                require(size <= expectedSize) { "Entry is longer than its recorded size" }
            }
            require(size == expectedSize) { "Entry is shorter than its recorded size" }
            return output.copyOf(size)
        } catch (e: java.util.zip.DataFormatException) {
            throw IllegalArgumentException("Corrupt deflate data", e)
        } finally {
            inflater.end()
        }
    }
}
