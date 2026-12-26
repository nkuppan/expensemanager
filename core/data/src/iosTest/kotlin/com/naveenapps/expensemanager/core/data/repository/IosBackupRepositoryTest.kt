package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.data.repository.backup.BackupContents
import com.naveenapps.expensemanager.core.data.repository.backup.BackupFixtureData
import com.naveenapps.expensemanager.core.data.repository.backup.BackupFormat
import com.naveenapps.expensemanager.core.data.repository.backup.IosFiles
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.IosDatabaseRestore
import com.naveenapps.expensemanager.core.database.createExpenseManagerDatabase
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.StoredIcon
import com.naveenapps.expensemanager.core.repository.BackupException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory

/**
 * Backup and restore on a real iOS database (OpenSpec change add-ios-backup-and-restore): a backup
 * restores after the swap a restart does, a broken file changes nothing, and a newer schema is
 * refused.
 */
@OptIn(ExperimentalForeignApi::class)
class IosBackupRepositoryTest {
    private val root = NSTemporaryDirectory().trimEnd('/') + "/backup-" + Uuid.random().toString()
    private val databaseDirectory = "$root/databases"
    private lateinit var database: ExpenseManagerDatabase
    private val dispatchers = AppCoroutineDispatchers(main = Dispatchers.Default, io = Dispatchers.Default, computation = Dispatchers.Default)

    private val created = Instant.fromEpochMilliseconds(1_764_000_000_123)
    private val wallet = Account("wallet", "Wallet", AccountType.REGULAR, StoredIcon("payments", "#43A546"), created, created, sequence = 0, amount = 100.0)
    private val card = Account("card", "Card", AccountType.CREDIT, StoredIcon("credit_card", "#2196F3"), created, created, sequence = 1, amount = -20.0)

    @BeforeTest
    fun open() {
        database = createExpenseManagerDatabase(databaseDirectory)
    }

    @AfterTest
    fun close() {
        database.close()
        NSFileManager.defaultManager.removeItemAtPath(root, error = null)
    }

    private fun backups() = IosBackupRepository(database, dispatchers, databaseDirectory, filesDirectory = root)

    private fun accounts() = AccountRepositoryImpl(database.accountDao(), dispatchers)

    /** What SharedApp.restart() does to the database: close, swap the staged file in, open. */
    private fun restart() {
        database.close()
        IosDatabaseRestore.applyIfPending(databaseDirectory)
        database = createExpenseManagerDatabase(databaseDirectory)
    }

    @Test
    fun aBackupRestoresAfterTheSwap() = runTest {
        accounts().addAccount(wallet)
        IosFiles.write("$root/category_images/food.png", ByteArray(64) { it.toByte() })
        val file = "$root/out/${backups().backupFileName()}"
        assertIs<Resource.Success<Boolean>>(backups().backupData(file, passphrase = "secret"))

        accounts().addAccount(card)
        NSFileManager.defaultManager.removeItemAtPath("$root/category_images", error = null)
        assertIs<Resource.Success<Boolean>>(backups().restoreData("file://$file", passphrase = "secret"))
        restart()

        assertEquals(listOf("wallet"), accounts().getAccounts().first().map { it.id })
        assertContentEquals(ByteArray(64) { it.toByte() }, IosFiles.read("$root/category_images/food.png"))
        IosDatabaseRestore.confirmRestored(databaseDirectory)
    }

    @Test
    fun aBrokenFileChangesNothing() = runTest {
        accounts().addAccount(wallet)
        val file = "$root/broken.aes"
        IosFiles.write(file, ByteArray(100) { 7 })

        assertIs<Resource.Error>(backups().restoreData(file, passphrase = null))
        assertFalse(IosDatabaseRestore.isPending(databaseDirectory))
        restart()
        assertEquals(listOf("wallet"), accounts().getAccounts().first().map { it.id })
    }

    @Test
    fun aNewerSchemaIsRefused() = runTest {
        // The Android-made fixture database's header with a version this app doesn't know.
        val newer = BackupFixtureData.database.copyOf().also { it[63] = 99 }
        val file = "$root/newer.aes"
        IosFiles.write(file, BackupFormat.encode(BackupContents(newer, emptyMap()), passphrase = null))

        val result = assertIs<Resource.Error>(backups().restoreData(file, passphrase = null))
        assertEquals(BackupException.Reason.NEWER_VERSION, assertIs<BackupException>(result.exception).reason)
        assertFalse(IosDatabaseRestore.isPending(databaseDirectory))
    }

    @Test
    fun anAndroidBackupDecodes() = runTest {
        // The fixture's "database" isn't a real one, so it is refused after decoding: what matters
        // is that the Android file got that far (format and encryption read on iOS).
        val result = assertIs<Resource.Error>(
            backups().restoreData(writeFixture(), passphrase = BackupFixtureData.PASSPHRASE),
        )
        assertEquals(BackupException.Reason.INVALID_FILE, assertIs<BackupException>(result.exception).reason)
        assertTrue(!IosDatabaseRestore.isPending(databaseDirectory))
    }

    private fun writeFixture(): String {
        val file = "$root/android.aes"
        IosFiles.write(file, com.naveenapps.expensemanager.core.data.repository.backup.BackupFixtures.bytes(BackupFixtureData.PASSPHRASE_PROTECTED))
        return file
    }
}
