package com.naveenapps.expensemanager.core.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import com.naveenapps.expensemanager.core.data.repository.backup.BackupArchive
import com.naveenapps.expensemanager.core.data.repository.backup.BackupContents
import com.naveenapps.expensemanager.core.data.repository.backup.BackupFormat
import com.naveenapps.expensemanager.core.database.DATABASE_NAME
import com.naveenapps.expensemanager.core.database.DATABASE_VERSION
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.PendingDatabaseRestore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.BackupException
import com.naveenapps.expensemanager.core.repository.BackupException.Reason
import com.naveenapps.expensemanager.core.repository.BackupRepository
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.withContext

/**
 * Replaces de.raphaelebner:roomdatabasebackup, which crashed with "Unable to resume activity":
 * it kept its state (the database, the file name) in the RoomBackup instance and handled the
 * file-picker result on the main thread during onResume. When the Activity was recreated while
 * the picker was open (rotation, theme or locale change, or the process being killed in the
 * background) the new instance received the result with no database set, and `roomDatabase!!`
 * threw. It also closed the shared database and killed the process, even after a plain backup.
 *
 * Here the picker lives in Compose (the result survives recreation), the work runs on IO,
 * a backup never closes the database, and a restore is staged and swapped in at next start.
 */
class BackupRepositoryImpl(
    private val context: Context,
    private val database: ExpenseManagerDatabase,
    private val dispatchers: AppCoroutineDispatchers,
) : BackupRepository {

    override fun backupFileName(): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(System.currentTimeMillis())
        return "expense-manager-$stamp.$BACKUP_EXTENSION"
    }

    override suspend fun backupData(uri: String, passphrase: String?): Resource<Boolean> = withContext(dispatchers.io) {
        runCatchingBackup {
            val contents = BackupContents(snapshotDatabase(), BackupArchive.readImages(context.filesDir))
            val encrypted = BackupFormat.encode(contents, passphrase)
            val output = context.contentResolver.openOutputStream(Uri.parse(uri))
                ?: throw BackupException(Reason.IO)
            output.use { it.write(encrypted) }
        }
    }

    override suspend fun restoreData(uri: String, passphrase: String?): Resource<Boolean> = withContext(dispatchers.io) {
        runCatchingBackup {
            val raw = context.contentResolver.openInputStream(uri.toUri())?.use { it.readBytes() }
                ?: throw BackupException(Reason.IO)
            // Plain .sqlite3, built-in key or passphrase; format 1 or 2 (shared code, BackupFormat).
            val contents = BackupFormat.decode(raw, passphrase)
            val restored = contents.database
            // Room can migrate an older schema up, but can't open a newer one, nor one older than
            // the oldest registered migration.
            val version = BackupFormat.userVersion(restored)
            if (version > DATABASE_VERSION) {
                throw BackupException(Reason.NEWER_VERSION)
            }
            if (version < PendingDatabaseRestore.OLDEST_RESTORABLE_VERSION) {
                throw BackupException(Reason.INVALID_FILE)
            }
            // Any SQLite file passes the header check; make sure it's actually ours.
            if (PendingDatabaseRestore.missingRequiredTables(context, restored).isNotEmpty()) {
                throw BackupException(Reason.INVALID_FILE)
            }
            PendingDatabaseRestore.stage(context, DATABASE_NAME, restored)
            // Images get new random names when saved, so restoring them alongside the
            // current ones can't overwrite anything the user still has.
            BackupArchive.extractImages(contents.images, context.filesDir)
        }
    }

    override suspend fun protectBackup(
        sourceUri: String,
        destinationUri: String,
        passphrase: String,
    ): Resource<Boolean> = withContext(dispatchers.io) {
        runCatchingBackup {
            val raw = context.contentResolver.openInputStream(Uri.parse(sourceUri))?.use { it.readBytes() }
                ?: throw BackupException(Reason.IO)
            val protectedBackup = BackupFormat.addPassphrase(raw, passphrase)
            val output = context.contentResolver.openOutputStream(Uri.parse(destinationUri))
                ?: throw BackupException(Reason.IO)
            output.use { it.write(protectedBackup) }
        }
    }

    /**
     * A consistent copy of the database file while Room keeps it open. The checkpoint moves WAL
     * frames into the main file; the (empty) write transaction then blocks writers, and so any
     * further checkpoint, while the file is read. Room's writer connection is exclusive in its
     * pool, so the checkpoint and the read happen on the one connection that may write.
     */
    private suspend fun snapshotDatabase(): ByteArray = database.useWriterConnection { transactor ->
        transactor.usePrepared("PRAGMA wal_checkpoint(TRUNCATE)") { it.step() }
        // An immediate transaction holds the write lock (in WAL mode the same as the EXCLUSIVE one
        // SupportSQLite's beginTransaction() took), so nothing can write or checkpoint meanwhile.
        transactor.immediateTransaction { context.getDatabasePath(DATABASE_NAME).readBytes() }
    }

    private inline fun runCatchingBackup(block: () -> Unit): Resource<Boolean> = try {
        block()
        Resource.Success(true)
    } catch (e: CancellationException) {
        throw e
    } catch (e: BackupException) {
        Log.w(TAG, "Backup/restore failed: ${e.reason}", e)
        Resource.Error(e)
    } catch (e: IOException) {
        Log.w(TAG, "Backup/restore I/O failure", e)
        Resource.Error(BackupException(Reason.IO, e))
    } catch (e: Exception) {
        // SecurityException (revoked document permission), provider failures, etc.
        Log.e(TAG, "Backup/restore failed", e)
        Resource.Error(BackupException(Reason.IO, e))
    }

    companion object {
        private const val TAG = "Backup"
        private const val BACKUP_EXTENSION = "sqlite3.aes"
    }
}
