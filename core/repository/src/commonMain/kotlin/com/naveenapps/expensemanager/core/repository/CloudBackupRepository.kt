package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.Resource

/** A backup stored in the user's Google Drive (the app's hidden folder there). */
data class CloudBackup(
    val id: String,
    val name: String,
    /** Epoch millis the backup was uploaded. */
    val createdAt: Long,
    val sizeBytes: Long,
)

/**
 * Backups in the user's Google Drive, an optional extra next to the folder and in-app backups.
 * The file is the same encrypted backup format as every other backup, but always protected with
 * the user's passphrase: the built-in key is public, so it isn't enough for a file that leaves
 * the phone.
 *
 * The app never stores a Google credential. The screen asks Google for a short-lived access token
 * (it needs an Activity for the consent dialog) and passes it to [setAccessToken] before each use.
 */
interface CloudBackupRepository {

    /** Sets (or with null clears) the access token the next calls use. */
    fun setAccessToken(token: String?)

    /**
     * Whether the user connected Drive before on this phone, so the Backup page can reconnect
     * quietly when it opens. Only this yes/no is kept, never a token.
     */
    fun isRemembered(): Boolean

    fun setRemembered(remembered: Boolean)

    /** The backups in Drive, newest first. */
    suspend fun list(): Resource<List<CloudBackup>>

    /** Encrypts a backup with [passphrase] and uploads it. */
    suspend fun backup(passphrase: String): Resource<CloudBackup>

    /**
     * Downloads the backup [id] and stages it like [BackupRepository.restoreData]; on success the
     * app must restart. Fails with a [BackupException] for a wrong passphrase or a bad file.
     */
    suspend fun restore(id: String, passphrase: String): Resource<Boolean>

    companion object {
        /** Google's scope for a hidden, app-only folder in Drive (non-sensitive). */
        const val DRIVE_APP_DATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    }
}

class CloudBackupException(val reason: Reason, cause: Throwable? = null) : Exception(reason.name, cause) {
    enum class Reason {
        /** No access token, or Google rejected it: ask for authorization again. */
        SIGN_IN_REQUIRED,

        /** The user's Drive is full. */
        STORAGE_FULL,

        /** The network failed. */
        NETWORK,

        /** Anything else. */
        FAILED,
    }
}
