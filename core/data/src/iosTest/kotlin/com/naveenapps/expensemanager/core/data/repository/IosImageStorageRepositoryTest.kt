package com.naveenapps.expensemanager.core.data.repository

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.test.runTest
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.writeToFile
import platform.UIKit.UIColor
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIRectFill

/** Pictures on iOS (OpenSpec change add-ios-photos): saved downscaled where backups look, deletable. */
@OptIn(ExperimentalForeignApi::class)
class IosImageStorageRepositoryTest {
    private val root = NSTemporaryDirectory().trimEnd('/') + "/images-" + Uuid.random().toString()

    @AfterTest
    fun clean() {
        NSFileManager.defaultManager.removeItemAtPath(root, error = null)
    }

    /** A 2000 × 1000 PNG, like a large photo. */
    private fun largeImage(): String {
        val format = UIGraphicsImageRendererFormat.defaultFormat().apply { scale = 1.0 }
        val image = UIGraphicsImageRenderer(size = CGSizeMake(2000.0, 1000.0), format = format).imageWithActions { _ ->
            UIColor.redColor.setFill()
            UIRectFill(CGRectMake(0.0, 0.0, 2000.0, 1000.0))
        }
        NSFileManager.defaultManager.createDirectoryAtPath(root, withIntermediateDirectories = true, attributes = null, error = null)
        val path = "$root/source.png"
        assertTrue(UIImagePNGRepresentation(image)!!.writeToFile(path, atomically = true))
        return path
    }

    @Test
    fun aCategoryImageIsSavedDownscaledInItsBackupFolder() = runTest {
        val images = IosImageStorageRepository(filesDirectory = root)
        val saved = assertNotNull(images.saveCategoryImage(largeImage()))

        assertTrue(saved.startsWith("$root/category_images/") && saved.endsWith(".jpg"), saved)
        val image = assertNotNull(UIImage.imageWithContentsOfFile(saved))
        image.size.useContents {
            assertEquals(512.0, width)
            assertEquals(256.0, height)
        }

        images.deleteCategoryImage(saved)
        assertFalse(NSFileManager.defaultManager.fileExistsAtPath(saved))
    }

    @Test
    fun attachmentsAndAccountImagesGoToTheirOwnFolders() = runTest {
        val images = IosImageStorageRepository(filesDirectory = root)
        assertTrue(assertNotNull(images.saveAccountImage(largeImage())).startsWith("$root/account_images/"))
        assertTrue(assertNotNull(images.saveTransactionAttachment("file://" + largeImage())).startsWith("$root/transaction_attachments/"))
    }

    @Test
    fun aMissingFileSavesNothing() = runTest {
        assertEquals(null, IosImageStorageRepository(filesDirectory = root).saveCategoryImage("$root/none.jpg"))
    }
}
