package com.naveenapps.expensemanager.core.data.repository.backup

import com.naveenapps.expensemanager.core.repository.BackupException
import com.naveenapps.expensemanager.core.repository.BackupException.Reason
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

/**
 * The backup format on the JVM and the iOS simulator (OpenSpec change
 * make-backup-format-multiplatform, spec "Backup layouts are stable" and the rest of
 * `backup-format`). The fixtures were recorded with the previous Android implementation, so they
 * stand for the backups users already have.
 */
class BackupFormatTest {

    @BeforeTest
    fun prepare() = prepareCryptoForTest()

    private val contents = BackupContents(BackupFixtureData.database, BackupFixtureData.images)

    private fun assertSameContents(expected: BackupContents, actual: BackupContents) {
        assertContentEquals(expected.database, actual.database)
        assertEquals(expected.images.keys, actual.images.keys)
        expected.images.forEach { (path, bytes) -> assertContentEquals(bytes, actual.images.getValue(path), path) }
    }

    private suspend fun assertFailsWithReason(reason: Reason, block: suspend () -> Unit) {
        val error = assertFailsWith<BackupException> { block() }
        assertEquals(reason, error.reason)
    }

    // region backups made by earlier versions

    @Test
    fun theFixturesAreThere() {
        assertEquals(
            setOf(BackupFixtureData.BUILT_IN_KEY, BackupFixtureData.PASSPHRASE_PROTECTED, BackupFixtureData.FORMAT_1_BUILT_IN_KEY, BackupFixtureData.PLAIN_SQLITE),
            BackupFixtures.names,
        )
    }

    @Test
    fun aBuiltInKeyBackupDecodes() = runTest {
        assertSameContents(contents, BackupFormat.decode(BackupFixtures.bytes(BackupFixtureData.BUILT_IN_KEY), passphrase = null))
    }

    @Test
    fun aPassphraseBackupWithNonAsciiCharactersDecodes() = runTest {
        assertSameContents(contents, BackupFormat.decode(BackupFixtures.bytes(BackupFixtureData.PASSPHRASE_PROTECTED), BackupFixtureData.PASSPHRASE))
    }

    @Test
    fun aFormat1BackupDecodesWithoutImages() = runTest {
        assertSameContents(BackupContents(BackupFixtureData.database, emptyMap()), BackupFormat.decode(BackupFixtures.bytes(BackupFixtureData.FORMAT_1_BUILT_IN_KEY), passphrase = null))
    }

    @Test
    fun aPlainSqliteBackupDecodes() = runTest {
        assertSameContents(BackupContents(BackupFixtureData.database, emptyMap()), BackupFormat.decode(BackupFixtures.bytes(BackupFixtureData.PLAIN_SQLITE), passphrase = null))
    }

    @Test
    fun theSchemaVersionIsRead() = runTest {
        val decoded = BackupFormat.decode(BackupFixtures.bytes(BackupFixtureData.BUILT_IN_KEY), passphrase = null)
        assertEquals(BackupFixtureData.USER_VERSION, BackupFormat.userVersion(decoded.database))
    }

    // endregion

    // region round trips

    @Test
    fun aBuiltInKeyBackupRoundTrips() = runTest {
        val encoded = BackupFormat.encode(contents, passphrase = null)
        assertTrue(ZipCodec.isZip(BackupCipher.decrypt(encoded, "YOUR_SECRET_PASSWORD")))
        assertSameContents(contents, BackupFormat.decode(encoded, passphrase = null))
    }

    @Test
    fun aPassphraseBackupRoundTrips() = runTest {
        val encoded = BackupFormat.encode(contents, BackupFixtureData.PASSPHRASE)
        assertTrue(BackupCipher.isPassphraseProtected(encoded))
        assertSameContents(contents, BackupFormat.decode(encoded, BackupFixtureData.PASSPHRASE))
    }

    @Test
    fun addingAPassphraseKeepsThePayload() = runTest {
        val format1 = BackupFixtures.bytes(BackupFixtureData.FORMAT_1_BUILT_IN_KEY)
        val protectedBackup = BackupFormat.addPassphrase(format1, "correct horse")
        assertSameContents(BackupContents(BackupFixtureData.database, emptyMap()), BackupFormat.decode(protectedBackup, "correct horse"))
        assertContentEquals(BackupCipher.decrypt(format1, "YOUR_SECRET_PASSWORD"), BackupCipher.decryptWithPassphrase(protectedBackup, "correct horse"))
    }

    @Test
    fun aBackupWithAPassphraseCantGetAnother() = runTest {
        assertFailsWithReason(Reason.INVALID_FILE) { BackupFormat.addPassphrase(BackupFixtures.bytes(BackupFixtureData.PASSPHRASE_PROTECTED), "again") }
    }

    // endregion

    // region errors

    @Test
    fun aPassphraseBackupNeedsItsPassphrase() = runTest {
        val backup = BackupFixtures.bytes(BackupFixtureData.PASSPHRASE_PROTECTED)
        assertFailsWithReason(Reason.PASSPHRASE_REQUIRED) { BackupFormat.decode(backup, passphrase = null) }
        assertFailsWithReason(Reason.WRONG_PASSPHRASE) { BackupFormat.decode(backup, "battery staple") }
    }

    @Test
    fun aTamperedOrForeignFileIsInvalid() = runTest {
        val tampered = BackupFixtures.bytes(BackupFixtureData.BUILT_IN_KEY).also { it[it.size / 2] = (it[it.size / 2] + 1).toByte() }
        assertFailsWithReason(Reason.INVALID_FILE) { BackupFormat.decode(tampered, passphrase = null) }
        assertFailsWithReason(Reason.INVALID_FILE) { BackupFormat.decode(ByteArray(500) { (it * 31).toByte() }, passphrase = null) }
        assertFailsWithReason(Reason.INVALID_FILE) { BackupFormat.decode(ByteArray(3), passphrase = null) }
    }

    @Test
    fun aPayloadThatIsntADatabaseIsInvalid() = runTest {
        val notADatabase = BackupCipher.encrypt("just some text".encodeToByteArray(), "YOUR_SECRET_PASSWORD")
        assertFailsWithReason(Reason.INVALID_FILE) { BackupFormat.decode(notADatabase, passphrase = null) }
    }

    @Test
    fun pathTraversalEntriesAreRejected() = runTest {
        listOf("files/transaction_attachments/../../shared_prefs/x.xml", "files/../evil", "files/category_images/sub/x", "files/unknown_folder/x", "other.txt").forEach { name ->
            val archive = ZipCodec.write(listOf(BackupFormat.DATABASE_ENTRY to BackupFixtureData.database, name to byteArrayOf(1)))
            assertFailsWithReason(Reason.INVALID_FILE) { BackupFormat.decode(BackupCipher.encrypt(archive, "YOUR_SECRET_PASSWORD"), passphrase = null) }
        }
    }

    @Test
    fun anArchiveWithoutTheDatabaseIsRejected() = runTest {
        val archive = ZipCodec.write(listOf("files/category_images/a.jpg" to byteArrayOf(1)))
        assertFailsWithReason(Reason.INVALID_FILE) { BackupFormat.decode(BackupCipher.encrypt(archive, "YOUR_SECRET_PASSWORD"), passphrase = null) }
    }

    // endregion
}
