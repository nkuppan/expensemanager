package com.naveenapps.expensemanager.core.data.repository.backup

import com.naveenapps.expensemanager.core.repository.BackupException
import com.naveenapps.expensemanager.core.repository.BackupException.Reason
import kotlin.coroutines.cancellation.CancellationException

/** What a backup holds: the database file and the user's images, keyed "<image folder>/<file name>". */
internal class BackupContents(val database: ByteArray, val images: Map<String, ByteArray>)

/**
 * The backup file format on every platform (OpenSpec change make-backup-format-multiplatform,
 * design D4). Reading and writing files, the database snapshot and staging a restore are the
 * platform's job; this only turns [BackupContents] into backup bytes and back.
 *
 * Layouts read: a plain SQLite database (the oldest backups), the built-in key, and a passphrase
 * ("EMB2"); see [BackupCipher]. The decrypted payload is a zip of the database and the images
 * (format 2) or the bare database (format 1). New backups are format 2 with the built-in key, or
 * with the passphrase when the user set one.
 */
internal object BackupFormat {
    const val DATABASE_ENTRY = "database.sqlite3"
    private const val FILES_PREFIX = "files/"

    /** Folders under the app's files folder that hold user images (see ImageStorageRepositoryImpl). */
    val IMAGE_DIRECTORIES = listOf("category_images", "account_images", "transaction_attachments")

    // Kept as-is so backups made with earlier versions still decrypt. It ships in the app, so it
    // only obfuscates; users who want real encryption set a passphrase.
    private const val BUILT_IN_PASSWORD = "YOUR_SECRET_PASSWORD"

    suspend fun encode(contents: BackupContents, passphrase: String?): ByteArray {
        val entries = listOf(DATABASE_ENTRY to contents.database) +
            contents.images.entries.sortedBy { it.key }.map { (path, bytes) -> "$FILES_PREFIX${safeImagePath(path)}" to bytes }
        val archive = ZipCodec.write(entries)
        return if (passphrase.isNullOrEmpty()) BackupCipher.encrypt(archive, BUILT_IN_PASSWORD) else BackupCipher.encryptWithPassphrase(archive, passphrase)
    }

    /**
     * The contents of a backup file. Throws [BackupException]: PASSPHRASE_REQUIRED / WRONG_PASSPHRASE
     * for a passphrase backup without or with the wrong passphrase, INVALID_FILE for anything that
     * isn't one of ours (tampered, truncated, foreign, or not a SQLite database inside).
     */
    suspend fun decode(bytes: ByteArray, passphrase: String?): BackupContents {
        val payload = when {
            bytes.isSqliteDatabase() -> bytes
            BackupCipher.isPassphraseProtected(bytes) -> decryptWithPassphrase(bytes, passphrase)
            else -> decryptWithBuiltInKey(bytes)
        }
        val contents = if (ZipCodec.isZip(payload)) readArchive(payload) else BackupContents(payload, emptyMap())
        if (!contents.database.isSqliteDatabase()) throw BackupException(Reason.INVALID_FILE)
        return contents
    }

    /**
     * [bytes] (a built-in-key or plain backup) protected with [passphrase] instead, its payload
     * unchanged (a format 1 database stays format 1). A backup that already has a passphrase is
     * INVALID_FILE, as before.
     */
    suspend fun addPassphrase(bytes: ByteArray, passphrase: String): ByteArray {
        val payload = when {
            BackupCipher.isPassphraseProtected(bytes) -> throw BackupException(Reason.INVALID_FILE)
            bytes.isSqliteDatabase() -> bytes
            else -> decryptWithBuiltInKey(bytes)
        }
        return BackupCipher.encryptWithPassphrase(payload, passphrase)
    }

    /** The schema version in a database file's header. */
    fun userVersion(database: ByteArray): Int = database.sqliteUserVersion()

    private suspend fun decryptWithBuiltInKey(bytes: ByteArray): ByteArray = try {
        BackupCipher.decrypt(bytes, BUILT_IN_PASSWORD)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw BackupException(Reason.INVALID_FILE, e)
    }

    private suspend fun decryptWithPassphrase(bytes: ByteArray, passphrase: String?): ByteArray {
        if (passphrase.isNullOrEmpty()) throw BackupException(Reason.PASSPHRASE_REQUIRED)
        return try {
            BackupCipher.decryptWithPassphrase(bytes, passphrase)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalArgumentException) {
            throw BackupException(Reason.INVALID_FILE, e)
        } catch (e: Exception) {
            // GCM's tag check fails for a wrong passphrase (and for a tampered file).
            throw BackupException(Reason.WRONG_PASSPHRASE, e)
        }
    }

    private fun readArchive(payload: ByteArray): BackupContents {
        val entries = try {
            ZipCodec.read(payload)
        } catch (e: IllegalArgumentException) {
            throw BackupException(Reason.INVALID_FILE, e)
        }
        var database: ByteArray? = null
        val images = mutableMapOf<String, ByteArray>()
        entries.forEach { (name, data) ->
            when {
                // A directory entry.
                name.endsWith("/") -> Unit

                name == DATABASE_ENTRY -> database = data

                name.startsWith(FILES_PREFIX) -> images[safeImagePath(name.removePrefix(FILES_PREFIX))] = data

                else -> throw BackupException(Reason.INVALID_FILE)
            }
        }
        return BackupContents(database ?: throw BackupException(Reason.INVALID_FILE), images)
    }

    /**
     * Only "<image folder>/<plain file name>" is accepted, which also stops a crafted backup from
     * writing outside the app's folders ("zip slip": names with ../ or a path).
     */
    private fun safeImagePath(path: String): String {
        val parts = path.split('/')
        val valid = parts.size == 2 &&
            parts[0] in IMAGE_DIRECTORIES &&
            parts[1].isNotBlank() &&
            parts[1] != "." &&
            parts[1] != ".." &&
            '\\' !in parts[1]
        if (!valid) throw BackupException(Reason.INVALID_FILE)
        return path
    }
}
