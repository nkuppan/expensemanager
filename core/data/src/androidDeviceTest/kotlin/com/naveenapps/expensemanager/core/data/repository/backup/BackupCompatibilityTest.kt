package com.naveenapps.expensemanager.core.data.repository.backup

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The shared backup cipher against the pinned previous implementation on a phone, with Android's
 * own crypto providers (Conscrypt/BouncyCastle) instead of the desktop JDK the unit tests use
 * (OpenSpec change make-backup-format-multiplatform, design D6), including a passphrase with
 * non-ASCII characters (its UTF-8 bytes go into PBKDF2).
 */
@RunWith(AndroidJUnit4::class)
class BackupCompatibilityTest {

    private val payload = ByteArray(5000) { (it % 251).toByte() }

    @Test
    fun builtInKeyBothWays() = runBlocking<Unit> {
        assertArrayEquals(payload, BackupCipher.decrypt(LegacyBackupCipher.encrypt(payload, PASSWORD), PASSWORD))
        assertArrayEquals(payload, LegacyBackupCipher.decrypt(BackupCipher.encrypt(payload, PASSWORD), PASSWORD))
    }

    @Test
    fun nonAsciiPassphraseBothWays() = runBlocking<Unit> {
        assertArrayEquals(payload, BackupCipher.decryptWithPassphrase(LegacyBackupCipher.encryptWithPassphrase(payload, PASSPHRASE), PASSPHRASE))
        assertArrayEquals(payload, LegacyBackupCipher.decryptWithPassphrase(BackupCipher.encryptWithPassphrase(payload, PASSPHRASE), PASSPHRASE))
    }

    @Test
    fun aWholeBackupBothWays() = runBlocking<Unit> {
        val database = ByteArray(4096).also { "SQLite format 3\u0000".encodeToByteArray().copyInto(it) }
        val encoded = BackupFormat.encode(BackupContents(database, mapOf("category_images/a.png" to byteArrayOf(1, 2, 3))), PASSPHRASE)
        val legacy = LegacyBackupArchive.read(LegacyBackupCipher.decryptWithPassphrase(encoded, PASSPHRASE))
        assertArrayEquals(database, legacy.database)
        assertArrayEquals(byteArrayOf(1, 2, 3), legacy.files.getValue("category_images/a.png"))
    }

    private companion object {
        const val PASSWORD = "YOUR_SECRET_PASSWORD"
        const val PASSPHRASE = "Pässwörd 🔐 ключ"
    }
}
