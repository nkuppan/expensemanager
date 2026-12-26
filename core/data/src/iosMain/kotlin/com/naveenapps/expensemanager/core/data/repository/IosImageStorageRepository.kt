package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.data.repository.backup.BackupFormat
import com.naveenapps.expensemanager.core.repository.ImageStorageRepository
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSFileManager
import platform.Foundation.writeToFile
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage

/**
 * Category and account pictures and transaction attachments on iOS (OpenSpec change
 * add-ios-photos): a JPEG with Android's size and quality (long edge at most 512 px, quality 85)
 * under [filesDirectory] in the backup format's folders, so backups carry them and restores keep
 * them on either platform. Redrawing applies the photo's orientation, as Android's EXIF rotation.
 */
@OptIn(ExperimentalForeignApi::class)
class IosImageStorageRepository(private val filesDirectory: String) : ImageStorageRepository {

    /** iOS's camera hands over the image itself; no capture file to prepare. */
    override fun createImageCaptureUri(): String = ""

    override suspend fun saveCategoryImage(sourceUri: String): String? = save(sourceUri, CATEGORY_IMAGE_DIR)

    override fun deleteCategoryImage(path: String) = delete(path)

    override suspend fun saveAccountImage(sourceUri: String): String? = save(sourceUri, ACCOUNT_IMAGE_DIR)

    override fun deleteAccountImage(path: String) = delete(path)

    override suspend fun saveTransactionAttachment(sourceUri: String): String? = save(sourceUri, TRANSACTION_ATTACHMENT_DIR)

    override fun deleteTransactionAttachment(path: String) = delete(path)

    private suspend fun save(source: String, folder: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val path = source.removePrefix("file://")
            val image = UIImage.imageWithContentsOfFile(path) ?: return@runCatching null
            val (width, height) = image.size.useContents { width to height }
            if (width <= 0.0 || height <= 0.0) return@runCatching null
            val scale = minOf(1.0, MAX_DIMENSION / maxOf(width, height))
            val target = CGSizeMake(width * scale, height * scale)
            val format = UIGraphicsImageRendererFormat.defaultFormat().apply { this.scale = 1.0 }
            val jpeg = UIGraphicsImageRenderer(size = target, format = format).JPEGDataWithCompressionQuality(JPEG_QUALITY) { _ ->
                image.drawInRect(CGRectMake(0.0, 0.0, width * scale, height * scale))
            }
            val directory = "$filesDirectory/$folder"
            NSFileManager.defaultManager.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
            val file = "$directory/${Uuid.random()}.jpg"
            if (!jpeg.writeToFile(file, atomically = true)) return@runCatching null
            // The picker's temporary copy is no longer needed.
            if (path.contains("/tmp/") || path.startsWith(platform.Foundation.NSTemporaryDirectory())) {
                NSFileManager.defaultManager.removeItemAtPath(path, null)
            }
            file
        }.getOrNull()
    }

    private fun delete(path: String) {
        runCatching { NSFileManager.defaultManager.removeItemAtPath(path, null) }
    }

    private companion object {
        val CATEGORY_IMAGE_DIR = BackupFormat.IMAGE_DIRECTORIES[0]
        val ACCOUNT_IMAGE_DIR = BackupFormat.IMAGE_DIRECTORIES[1]
        val TRANSACTION_ATTACHMENT_DIR = BackupFormat.IMAGE_DIRECTORIES[2]
        const val MAX_DIMENSION = 512.0
        const val JPEG_QUALITY = 0.85
    }
}
