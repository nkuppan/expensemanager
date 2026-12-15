package com.naveenapps.expensemanager.core.data.repository.backup

import java.io.File

/**
 * The user's images for a backup, on Android: read from and written back to the app's files folder
 * (filesDir). The backup format itself is shared code (BackupFormat).
 */
internal object BackupArchive {

    /** Every image in the [BackupFormat.IMAGE_DIRECTORIES] under [filesDir], keyed "<folder>/<file name>". */
    fun readImages(filesDir: File): Map<String, ByteArray> = BackupFormat.IMAGE_DIRECTORIES.flatMap { directory ->
        File(filesDir, directory).listFiles()?.filter { it.isFile }.orEmpty().map { file -> "$directory/${file.name}" to file.readBytes() }
    }.toMap()

    /** Writes [images] (as decoded by [BackupFormat]) under [filesDir], keeping existing files. */
    fun extractImages(images: Map<String, ByteArray>, filesDir: File) {
        images.forEach { (relativePath, data) ->
            val target = File(filesDir, relativePath)
            target.parentFile?.mkdirs()
            target.writeBytes(data)
        }
    }
}
