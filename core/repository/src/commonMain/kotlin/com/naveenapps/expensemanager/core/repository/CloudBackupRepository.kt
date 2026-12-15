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

    /** The automatic Drive backup setting, as last saved on this phone. */
    fun autoBackupState(): CloudAutoBackupState

    /**
     * Turns on automatic Drive backups: every automatic backup (see [AutoBackupRepository]) is also
     * uploaded. [passphrase] is kept encrypted with an Android Keystore key on this phone, since
     * nobody can be asked for it while the backup runs.
     */
    fun enableAutoBackup(passphrase: String, wifiOnly: Boolean)

    fun setAutoBackupWifiOnly(wifiOnly: Boolean)

    /** Turns it off and forgets the saved passphrase. */
    fun disableAutoBackup()

    /**
     * The scheduled upload, called after an automatic backup. Needs no screen: it asks Google for
     * a token without a dialog, which only works once the user has agreed in the Backup page.
     * Never throws; the outcome is also saved for [autoBackupState].
     */
    suspend fun autoBackup(): CloudAutoBackupResult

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

data class CloudAutoBackupState(
    val isEnabled: Boolean = false,
    val wifiOnly: Boolean = true,
    /** Epoch millis of the last scheduled upload that worked. */
    val lastBackupAt: Long? = null,
    /** The last scheduled upload could not start without the user: reconnect Drive. */
    val needsSignIn: Boolean = false,
)

enum class CloudAutoBackupResult {
    UPLOADED,

    /** Not turned on (or no saved passphrase). */
    NOT_CONFIGURED,

    /** Wi-Fi only is on and the connection is metered: tried again at the next run. */
    WAITING_FOR_WIFI,

    /** Google wants the user to agree again, which needs the screen. */
    SIGN_IN_REQUIRED,

    FAILED,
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
