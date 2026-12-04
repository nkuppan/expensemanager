package com.naveenapps.expensemanager.core.data.repository.backup

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import platform.zlib.Z_DEFAULT_COMPRESSION
import platform.zlib.Z_DEFAULT_STRATEGY
import platform.zlib.Z_DEFLATED
import platform.zlib.Z_FINISH
import platform.zlib.Z_OK
import platform.zlib.Z_STREAM_END
import platform.zlib.deflate as zlibDeflate
import platform.zlib.deflateBound
import platform.zlib.deflateEnd
import platform.zlib.deflateInit2_
import platform.zlib.inflate as zlibInflate
import platform.zlib.inflateEnd
import platform.zlib.inflateInit2_
import platform.zlib.z_stream
import platform.zlib.zlibVersion

/**
 * Raw deflate through the system zlib (design D3): window bits -15 means no zlib header, as zip
 * entries are stored. Same default level as java.util.zip.
 */
@OptIn(ExperimentalForeignApi::class)
internal actual object RawDeflate {
    private const val RAW_WINDOW_BITS = -15
    private const val MEMORY_LEVEL = 8

    actual fun deflate(data: ByteArray): ByteArray = memScoped {
        val stream = alloc<z_stream>()
        check(deflateInit2_(stream.ptr, Z_DEFAULT_COMPRESSION, Z_DEFLATED, RAW_WINDOW_BITS, MEMORY_LEVEL, Z_DEFAULT_STRATEGY, zlibVersion()?.toKString(), sizeOf<z_stream>().toInt()) == Z_OK) {
            "zlib deflateInit2 failed"
        }
        try {
            val output = ByteArray(deflateBound(stream.ptr, data.size.convert()).toInt() + 16)
            // An empty array can't be pinned at index 0; zlib reads nothing when avail_in is 0.
            val input = if (data.isEmpty()) ByteArray(1) else data
            val result = input.usePinned { pinnedInput ->
                output.usePinned { pinnedOutput ->
                    stream.next_in = pinnedInput.addressOf(0).reinterpret()
                    stream.avail_in = data.size.convert()
                    stream.next_out = pinnedOutput.addressOf(0).reinterpret()
                    stream.avail_out = output.size.convert()
                    zlibDeflate(stream.ptr, Z_FINISH)
                }
            }
            check(result == Z_STREAM_END) { "zlib deflate failed ($result)" }
            output.copyOf(stream.total_out.toInt())
        } finally {
            deflateEnd(stream.ptr)
        }
    }

    actual fun inflate(data: ByteArray, expectedSize: Int): ByteArray = memScoped {
        val stream = alloc<z_stream>()
        require(inflateInit2_(stream.ptr, RAW_WINDOW_BITS, zlibVersion()?.toKString(), sizeOf<z_stream>().toInt()) == Z_OK) {
            "zlib inflateInit2 failed"
        }
        try {
            // One byte of room past the expected size, so a longer stream is caught.
            val output = ByteArray(expectedSize + 1)
            val input = if (data.isEmpty()) ByteArray(1) else data
            val result = input.usePinned { pinnedInput ->
                output.usePinned { pinnedOutput ->
                    stream.next_in = pinnedInput.addressOf(0).reinterpret()
                    stream.avail_in = data.size.convert()
                    stream.next_out = pinnedOutput.addressOf(0).reinterpret()
                    stream.avail_out = output.size.convert()
                    zlibInflate(stream.ptr, Z_FINISH)
                }
            }
            // Anything but the end of the stream: corrupt (Z_DATA_ERROR), truncated or longer (Z_BUF_ERROR).
            require(result == Z_STREAM_END) { "Corrupt or truncated deflate data ($result)" }
            val size = stream.total_out.toInt()
            require(size == expectedSize) { "Entry is $size bytes, not the recorded $expectedSize" }
            output.copyOf(size)
        } finally {
            inflateEnd(stream.ptr)
        }
    }
}
