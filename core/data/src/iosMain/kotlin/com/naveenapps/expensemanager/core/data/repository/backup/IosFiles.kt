package com.naveenapps.expensemanager.core.data.repository.backup

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile
import platform.posix.memcpy

/** Small file helpers for iOS backups (Foundation only). */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal object IosFiles {
    private val files get() = NSFileManager.defaultManager

    /** A plain path from a path or a `file://` URL (the document picker gives URLs). */
    fun pathOf(location: String): String = if (location.startsWith("file:")) {
        NSURL.URLWithString(location)?.path ?: location.removePrefix("file://")
    } else {
        location
    }

    fun read(path: String): ByteArray? {
        val data = NSData.dataWithContentsOfFile(path) ?: return null
        val size = data.length.toInt()
        if (size == 0) return ByteArray(0)
        return ByteArray(size).also { bytes -> bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) } }
    }

    fun write(path: String, bytes: ByteArray): Boolean {
        val directory = path.substringBeforeLast('/', "")
        if (directory.isNotEmpty()) files.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
        if (bytes.isEmpty()) return NSData().writeToFile(path, atomically = true)
        return bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong()).writeToFile(path, atomically = true) }
    }

    /** The names of the plain files in [directory] (none if it doesn't exist). */
    fun list(directory: String): List<String> = files.contentsOfDirectoryAtPath(directory, null).orEmpty()
        .mapNotNull { it as? String }
        .filter { name -> !name.startsWith(".") }
}
