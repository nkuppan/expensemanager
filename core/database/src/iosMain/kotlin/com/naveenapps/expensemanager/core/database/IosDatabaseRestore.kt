package com.naveenapps.expensemanager.core.database

import androidx.sqlite.driver.NativeSQLiteDriver
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.create
import platform.Foundation.writeToFile

/**
 * A restore on iOS (OpenSpec change add-ios-backup-and-restore), the counterpart of Android's
 * `PendingDatabaseRestore`: the restored database is staged next to the current one and swapped in
 * the next time the database is opened (`SharedApp` stops and starts the graph for that). The
 * current database is kept aside until the restored one has opened, so a failure can be undone.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
object IosDatabaseRestore {
    private val SUFFIXES = listOf("", "-wal", "-shm")
    private val files get() = NSFileManager.defaultManager

    private fun staged(directory: String) = "$directory/$DATABASE_NAME.restore"
    private fun previousDirectory(directory: String) = "$directory/previous_database"

    /** The required tables missing from the SQLite file [databaseBytes] (all of them if it won't open). */
    fun missingRequiredTables(databaseBytes: ByteArray): Set<String> {
        val path = NSTemporaryDirectory() + "restore-check-${databaseBytes.size}.db"
        return try {
            check(databaseBytes.writeTo(path))
            val connection = NativeSQLiteDriver().open(path)
            try {
                val present = mutableSetOf<String>()
                connection.prepare("SELECT name FROM sqlite_master WHERE type = 'table'").use { statement ->
                    while (statement.step()) present += statement.getText(0)
                }
                RestoreRules.REQUIRED_TABLES - present
            } finally {
                connection.close()
            }
        } catch (e: Exception) {
            RestoreRules.REQUIRED_TABLES
        } finally {
            SUFFIXES.forEach { files.removeItemAtPath(path + it, null) }
        }
    }

    /** Stages [databaseBytes] for [applyIfPending] (a temporary file, then a rename). */
    fun stage(directory: String, databaseBytes: ByteArray) {
        files.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
        val temp = staged(directory) + ".tmp"
        files.removeItemAtPath(temp, null)
        check(databaseBytes.writeTo(temp)) { "Unable to stage the restore" }
        files.removeItemAtPath(staged(directory), null)
        check(files.moveItemAtPath(temp, staged(directory), null)) { "Unable to stage the restore" }
    }

    /** True when a restore is waiting to be swapped in. */
    fun isPending(directory: String): Boolean = files.fileExistsAtPath(staged(directory))

    /**
     * Swaps a staged restore in before the database opens: the current file and its WAL/SHM are
     * moved aside (replaying an old WAL onto the restored file would corrupt it). On failure the
     * current database is put back and the staged copy dropped. Returns true when swapped.
     */
    fun applyIfPending(directory: String): Boolean {
        if (!isPending(directory)) return false
        val database = "$directory/$DATABASE_NAME"
        val previous = previousDirectory(directory)
        return try {
            files.removeItemAtPath(previous, null)
            files.createDirectoryAtPath(previous, withIntermediateDirectories = true, attributes = null, error = null)
            SUFFIXES.forEach { suffix ->
                if (files.fileExistsAtPath(database + suffix)) {
                    check(files.moveItemAtPath(database + suffix, "$previous/$DATABASE_NAME$suffix", null))
                }
            }
            check(files.moveItemAtPath(staged(directory), database, null))
            true
        } catch (e: Exception) {
            rollback(directory)
            files.removeItemAtPath(staged(directory), null)
            false
        }
    }

    /** The restored database opened: the copy kept for [rollback] is no longer needed. */
    fun confirmRestored(directory: String) {
        files.removeItemAtPath(previousDirectory(directory), null)
    }

    /** Puts back the database [applyIfPending] moved aside (after closing Room). False if there's none. */
    fun rollback(directory: String): Boolean {
        val previous = previousDirectory(directory)
        if (!files.fileExistsAtPath("$previous/$DATABASE_NAME")) return false
        val database = "$directory/$DATABASE_NAME"
        SUFFIXES.forEach { suffix ->
            files.removeItemAtPath(database + suffix, null)
            if (files.fileExistsAtPath("$previous/$DATABASE_NAME$suffix")) {
                files.moveItemAtPath("$previous/$DATABASE_NAME$suffix", database + suffix, null)
            }
        }
        files.removeItemAtPath(previous, null)
        return true
    }

    private fun ByteArray.writeTo(path: String): Boolean = if (isEmpty()) {
        NSData().writeToFile(path, atomically = true)
    } else {
        usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()).writeToFile(path, atomically = true) }
    }
}
