package com.naveenapps.expensemanager.core.data.repository.backup

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

/** BackupCipher on the JVM and the iOS simulator (the assertions of the previous Android-only test). */
class BackupCipherTest {

    private val database = BackupFixtureData.database

    @BeforeTest
    fun prepare() = prepareCryptoForTest()

    @Test
    fun roundTripRestoresTheSameBytes() = runTest {
        val encrypted = BackupCipher.encrypt(database, PASSWORD)

        assertFalse(encrypted.isSqliteDatabase())
        assertEquals(12, encrypted.int32BigEndian(0))
        assertContentEquals(database, BackupCipher.decrypt(encrypted, PASSWORD))
    }

    @Test
    fun wrongPasswordIsRejected() = runTest {
        val encrypted = BackupCipher.encrypt(database, PASSWORD)
        assertFails { BackupCipher.decrypt(encrypted, "other") }
    }

    @Test
    fun tamperedFileIsRejected() = runTest {
        val encrypted = BackupCipher.encrypt(database, PASSWORD)
        encrypted[encrypted.size - 1] = (encrypted.last() + 1).toByte()
        assertFails { BackupCipher.decrypt(encrypted, PASSWORD) }
    }

    @Test
    fun randomFileIsRejected() = runTest {
        assertFailsWith<IllegalArgumentException> { BackupCipher.decrypt("not a backup at all".encodeToByteArray(), PASSWORD) }
    }

    @Test
    fun passphraseBackupRoundTripsAndIsDistinguishable() = runTest {
        val encrypted = BackupCipher.encryptWithPassphrase(database, "correct horse")

        assertTrue(BackupCipher.isPassphraseProtected(encrypted))
        assertFalse(BackupCipher.isPassphraseProtected(BackupCipher.encrypt(database, "legacy")))
        assertContentEquals(database, BackupCipher.decryptWithPassphrase(encrypted, "correct horse"))
    }

    @Test
    fun wrongPassphraseIsRejected() = runTest {
        val encrypted = BackupCipher.encryptWithPassphrase(database, "correct horse")
        assertFails { BackupCipher.decryptWithPassphrase(encrypted, "battery staple") }
    }

    @Test
    fun readsSqliteHeaderAndSchemaVersion() {
        assertTrue(database.isSqliteDatabase())
        assertEquals(BackupFixtureData.USER_VERSION, database.sqliteUserVersion())
        assertFalse(ByteArray(200).isSqliteDatabase())
    }

    private companion object {
        const val PASSWORD = "YOUR_SECRET_PASSWORD"
    }
}
