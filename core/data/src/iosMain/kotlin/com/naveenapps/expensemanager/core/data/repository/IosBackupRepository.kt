package com.naveenapps.expensemanager.core.data.repository

import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import com.naveenapps.expensemanager.core.data.repository.backup.BackupContents
import com.naveenapps.expensemanager.core.data.repository.backup.BackupFormat
import com.naveenapps.expensemanager.core.data.repository.backup.IosFiles
import com.naveenapps.expensemanager.core.database.DATABASE_NAME
import com.naveenapps.expensemanager.core.database.DATABASE_VERSION
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.IosDatabaseRestore
import com.naveenapps.expensemanager.core.database.RestoreRules
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.BackupException
import com.naveenapps.expensemanager.core.repository.BackupRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Backup and restore on iOS (OpenSpec change add-ios-backup-and-restore) in the shared format, so
 * backups move between Android and iOS. Locations are files the document picker gave (paths or
 * `file://` URLs). A restore is validated and staged; `SharedApp` swaps it in by restarting the
 * graph (iOS apps can't restart themselves). Images live in [filesDirectory]'s image folders.
 */
class IosBackupRepository(
    private val database: ExpenseManagerDatabase,
    private val dispatchers: AppCoroutineDispatchers,
    private val databaseDirectory: String,
    private val filesDirectory: String,
    private val clock: Clock = Clock.System,
) : BackupRepository {

    override fun backupFileName(): String {
        // As Android's yyyy-MM-dd-HHmmss in local time.
        val now = clock.now().toLocalDateTime(TimeZone.currentSystemDefault())
        fun two(value: Int) = value.toString().padStart(2, '0')
        val stamp = "${now.year}-${two(now.month.ordinal + 1)}-${two(now.day)}-${two(now.hour)}${two(now.minute)}${two(now.second)}"
        return "expense-manager-$stamp.$BACKUP_EXTENSION"
    }

    override suspend fun backupData(uri: String, passphrase: String?): Resource<Boolean> = withContext(dispatchers.io) {
        runCatchingBackup {
            val contents = BackupContents(snapshotDatabase(), readImages())
            val encrypted = BackupFormat.encode(contents, passphrase)
            if (!IosFiles.write(IosFiles.pathOf(uri), encrypted)) throw BackupException(BackupException.Reason.IO)
        }
    }

    override suspend fun restoreData(uri: String, passphrase: String?): Resource<Boolean> = withContext(dispatchers.io) {
        runCatchingBackup {
            val raw = IosFiles.read(IosFiles.pathOf(uri)) ?: throw BackupException(BackupException.Reason.IO)
            val contents = BackupFormat.decode(raw, passphrase)
            val restored = contents.database
            val version = BackupFormat.userVersion(restored)
            if (version > DATABASE_VERSION) throw BackupException(BackupException.Reason.NEWER_VERSION)
            if (version < RestoreRules.OLDEST_RESTORABLE_VERSION) throw BackupException(BackupException.Reason.INVALID_FILE)
            if (IosDatabaseRestore.missingRequiredTables(restored).isNotEmpty()) {
                throw BackupException(BackupException.Reason.INVALID_FILE)
            }
            IosDatabaseRestore.stage(databaseDirectory, restored)
            // Images get new random names when saved, so restoring them next to the current ones
            // can't overwrite anything the user still has (as Android).
            contents.images.forEach { (relativePath, data) ->
                if (!IosFiles.write("$filesDirectory/$relativePath", data)) throw BackupException(BackupException.Reason.IO)
            }
        }
    }

    override suspend fun protectBackup(sourceUri: String, destinationUri: String, passphrase: String): Resource<Boolean> = withContext(dispatchers.io) {
        runCatchingBackup {
            val raw = IosFiles.read(IosFiles.pathOf(sourceUri)) ?: throw BackupException(BackupException.Reason.IO)
            val protectedBackup = BackupFormat.addPassphrase(raw, passphrase)
            if (!IosFiles.write(IosFiles.pathOf(destinationUri), protectedBackup)) {
                throw BackupException(BackupException.Reason.IO)
            }
        }
    }

    /** A consistent copy of the open database, as Android's `snapshotDatabase`. */
    private suspend fun snapshotDatabase(): ByteArray = database.useWriterConnection { transactor ->
        transactor.usePrepared("PRAGMA wal_checkpoint(TRUNCATE)") { it.step() }
        transactor.immediateTransaction {
            IosFiles.read("$databaseDirectory/$DATABASE_NAME") ?: throw BackupException(BackupException.Reason.IO)
        }
    }

    private fun readImages(): Map<String, ByteArray> = BackupFormat.IMAGE_DIRECTORIES.flatMap { directory ->
        IosFiles.list("$filesDirectory/$directory").mapNotNull { name ->
            IosFiles.read("$filesDirectory/$directory/$name")?.let { "$directory/$name" to it }
        }
    }.toMap()

    private inline fun runCatchingBackup(block: () -> Unit): Resource<Boolean> = try {
        block()
        Resource.Success(true)
    } catch (e: CancellationException) {
        throw e
    } catch (e: BackupException) {
        Resource.Error(e)
    } catch (e: Exception) {
        Resource.Error(BackupException(BackupException.Reason.IO, e))
    }

    private companion object {
        const val BACKUP_EXTENSION = "sqlite3.aes"
    }
}
