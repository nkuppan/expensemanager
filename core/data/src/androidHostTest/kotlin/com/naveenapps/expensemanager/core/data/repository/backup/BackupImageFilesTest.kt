package com.naveenapps.expensemanager.core.data.repository.backup

import com.google.common.truth.Truth.assertThat
import java.io.File
import java.nio.file.Files
import org.junit.Test

/** The Android file side of backups: which images go in, and how they come back (the file part of the previous BackupArchiveTest). */
class BackupImageFilesTest {

    private fun tempDir(): File = Files.createTempDirectory("backup-test").toFile()

    @Test
    fun imagesAreReadFromTheImageFoldersOnlyAndExtractedBack() {
        val source = tempDir()
        File(source, "transaction_attachments").apply { mkdirs() }.resolve("a.jpg").writeBytes(byteArrayOf(1, 2))
        File(source, "category_images").apply { mkdirs() }.resolve("b.jpg").writeBytes(byteArrayOf(3))
        File(source, "unrelated").apply { mkdirs() }.resolve("c.txt").writeBytes(byteArrayOf(4))

        val images = BackupArchive.readImages(source)
        assertThat(images.keys).containsExactly("transaction_attachments/a.jpg", "category_images/b.jpg")

        val target = tempDir()
        File(target, "category_images").apply { mkdirs() }.resolve("kept.jpg").writeBytes(byteArrayOf(9))
        BackupArchive.extractImages(images, target)
        assertThat(File(target, "transaction_attachments/a.jpg").readBytes()).isEqualTo(byteArrayOf(1, 2))
        assertThat(File(target, "category_images/kept.jpg").readBytes()).isEqualTo(byteArrayOf(9))
        assertThat(File(target, "unrelated").exists()).isFalse()
    }
}
