package com.naveenapps.expensemanager.core.data.repository.backup

import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.repository.BackupException
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/**
 * The shared backup format against the pinned previous Android implementation (OpenSpec change
 * make-backup-format-multiplatform, design D5): older app versions must restore backups this
 * version makes, and zips java.util.zip wrote must keep reading.
 */
class BackupLegacyCompatibilityTest {

    private val contents = BackupContents(BackupFixtureData.database, BackupFixtureData.images)

    @Before
    fun prepare() = prepareCryptoForTest()

    private fun assertLegacyReads(payload: ByteArray) {
        val legacy = LegacyBackupArchive.read(payload)
        assertThat(legacy.database).isEqualTo(contents.database)
        assertThat(legacy.files.keys).isEqualTo(contents.images.keys)
        contents.images.forEach { (path, bytes) -> assertThat(legacy.files.getValue(path)).isEqualTo(bytes) }
    }

    @Test
    fun theOldCodeReadsNewBuiltInKeyBackups() = runBlocking<Unit> {
        val encoded = BackupFormat.encode(contents, passphrase = null)
        assertLegacyReads(LegacyBackupCipher.decrypt(encoded, "YOUR_SECRET_PASSWORD"))
    }

    @Test
    fun theOldCodeReadsNewPassphraseBackups() = runBlocking<Unit> {
        val encoded = BackupFormat.encode(contents, BackupFixtureData.PASSPHRASE)
        assertLegacyReads(LegacyBackupCipher.decryptWithPassphrase(encoded, BackupFixtureData.PASSPHRASE))
    }

    @Test
    fun zipInputStreamReadsTheSharedZips() {
        val zip = ZipCodec.write(listOf("a.txt" to "hello".encodeToByteArray(), "b.bin" to ByteArray(50_000) { (it % 13).toByte() }))
        val read = buildMap {
            ZipInputStream(ByteArrayInputStream(zip)).use { input ->
                while (true) {
                    val entry = input.nextEntry ?: break
                    put(entry.name, input.readBytes())
                }
            }
        }
        assertThat(read.keys).containsExactly("a.txt", "b.bin").inOrder()
        assertThat(read.getValue("a.txt").decodeToString()).isEqualTo("hello")
        assertThat(read.getValue("b.bin")).isEqualTo(ByteArray(50_000) { (it % 13).toByte() })
    }

    @Test
    fun aBackupTheOldCodeMakesNowDecodes() = runBlocking<Unit> {
        val filesDir = Files.createTempDirectory("legacy-images").toFile()
        BackupArchive.extractImages(contents.images, filesDir)
        val legacyBackup = LegacyBackupCipher.encrypt(LegacyBackupArchive.write(contents.database, filesDir), "YOUR_SECRET_PASSWORD")

        val decoded = BackupFormat.decode(legacyBackup, passphrase = null)

        assertThat(decoded.database).isEqualTo(contents.database)
        assertThat(decoded.images.keys).isEqualTo(contents.images.keys)
    }

    @Test
    fun aZipOutputStreamArchiveWithPathTraversalIsStillRejected() {
        val zip = ByteArrayOutputStream().also { output ->
            ZipOutputStream(output).use { zip ->
                zip.putNextEntry(ZipEntry(BackupFormat.DATABASE_ENTRY))
                zip.write(contents.database)
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("files/transaction_attachments/../../shared_prefs/x.xml"))
                zip.write(byteArrayOf(1))
                zip.closeEntry()
            }
        }.toByteArray()
        val backup = LegacyBackupCipher.encrypt(zip, "YOUR_SECRET_PASSWORD")

        val error = assertThrows(BackupException::class.java) { runBlocking { BackupFormat.decode(backup, passphrase = null) } }
        assertThat(error.reason).isEqualTo(BackupException.Reason.INVALID_FILE)
    }
}
