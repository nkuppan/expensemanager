package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.data.repository.backup.AutoBackupFiles
import com.naveenapps.expensemanager.core.data.repository.backup.IosFiles
import com.naveenapps.expensemanager.core.datastore.AutoBackupDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.AutoBackupError
import com.naveenapps.expensemanager.core.model.AutoBackupResult
import com.naveenapps.expensemanager.core.model.AutoBackupSettings
import com.naveenapps.expensemanager.core.model.BackupFile
import com.naveenapps.expensemanager.core.model.BackupKind
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.BackupRepository
import kotlin.time.Clock
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSTemporaryDirectory

/**
 * Automatic and "Back up now" backups on iOS (OpenSpec change add-ios-auto-backup): written to
 * [directory], the app's `Documents/Backups`, which the Files app shows under "On My iPhone →
 * Expense Manager". The same names and retention as Android (`AutoBackupFiles`, the last 7
 * automatic ones kept). No folder choice on iOS (design D2). Settings stay in the device-local
 * store, as on Android.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAutoBackupRepository(
    private val dataStore: AutoBackupDataStore,
    private val backupRepository: BackupRepository,
    private val dispatchers: AppCoroutineDispatchers,
    private val directory: String,
    private val clock: Clock = Clock.System,
) : AutoBackupRepository {

    private val lock = Mutex()

    override fun getSettings(): Flow<AutoBackupSettings> = dataStore.getSettings()

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.setEnabled(enabled)
    }

    override suspend fun setFrequency(frequency: com.naveenapps.expensemanager.core.model.AutoBackupFrequency) {
        dataStore.setFrequency(frequency)
    }

    /** iOS has one fixed folder in Files (design D2). */
    override suspend fun setFolder(treeUri: String): Boolean = false

    override suspend fun snoozeFailureWarning(untilMillis: Long) {
        dataStore.snoozeWarning(untilMillis)
    }

    override suspend fun markFailureNotified() {
        dataStore.setFailureNotified()
    }

    override suspend fun backupNow(kind: BackupKind): AutoBackupResult = withContext(dispatchers.io) {
        // A background run and "Back up now" can overlap; one backup at a time.
        lock.withLock { runBackup(kind) }
    }

    /**
     * Writes an automatic backup when one is due (enabled, and the last automatic one is at least
     * the frequency's interval old); [AutoBackupResult.SKIPPED] otherwise. Called at launch, on
     * return to the foreground and from the background task.
     */
    suspend fun backupIfDue(): AutoBackupResult {
        val settings = dataStore.getSettings().first()
        if (!settings.isEnabled) return AutoBackupResult.SKIPPED
        val last = settings.lastAutoBackupAt
        val interval = settings.frequency.intervalDays * DAY_MILLIS
        if (last != null && clock.now().toEpochMilliseconds() - last < interval) return AutoBackupResult.SKIPPED
        return backupNow(BackupKind.AUTO)
    }

    private suspend fun runBackup(kind: BackupKind): AutoBackupResult {
        val now = clock.now()
        val isAuto = kind == BackupKind.AUTO
        val name = if (isAuto) AutoBackupFiles.fileName(now) else AutoBackupFiles.manualFileName(now)
        val path = "$directory/$name"
        NSFileManager.defaultManager.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
        return when (backupRepository.backupData(path)) {
            is Resource.Success -> {
                if (isAuto) {
                    AutoBackupFiles.toDelete(IosFiles.list(directory), AutoBackupRepository.KEEP_LAST_BACKUPS)
                        .forEach { NSFileManager.defaultManager.removeItemAtPath("$directory/$it", null) }
                }
                dataStore.recordSuccess(now.toEpochMilliseconds(), isAuto = isAuto)
                AutoBackupResult.SUCCESS
            }

            is Resource.Error -> {
                // Don't leave a truncated file that looks like a backup.
                NSFileManager.defaultManager.removeItemAtPath(path, null)
                dataStore.recordError(AutoBackupError.WRITE_FAILED)
                AutoBackupResult.FAILED
            }
        }
    }

    override suspend fun getBackups(): List<BackupFile> = withContext(dispatchers.io) {
        IosFiles.list(directory).mapNotNull { name ->
            val parsed = AutoBackupFiles.parse(name) ?: return@mapNotNull null
            val path = "$directory/$name"
            val size = (NSFileManager.defaultManager.attributesOfItemAtPath(path, null)?.get(NSFileSize) as? Number)?.toLong() ?: 0L
            BackupFile(
                uri = path,
                name = name,
                createdAt = parsed.createdAt,
                sizeBytes = size,
                kind = if (parsed.isAuto) BackupKind.AUTO else BackupKind.MANUAL,
                // On the phone, removed with the app (the Files folder is the app's own).
                isInsideApp = true,
            )
        }.sortedByDescending { it.createdAt }
    }

    override suspend fun prepareShare(backup: BackupFile, passphrase: String?): String? = withContext(dispatchers.io) {
        if (passphrase.isNullOrEmpty()) return@withContext backup.uri
        val shareDirectory = NSTemporaryDirectory() + SHARE_DIRECTORY
        NSFileManager.defaultManager.removeItemAtPath(shareDirectory, null)
        NSFileManager.defaultManager.createDirectoryAtPath(shareDirectory, withIntermediateDirectories = true, attributes = null, error = null)
        val copy = "$shareDirectory/${backup.name}"
        when (backupRepository.protectBackup(backup.uri, copy, passphrase)) {
            is Resource.Success -> copy
            is Resource.Error -> null
        }
    }

    private companion object {
        const val DAY_MILLIS = 24L * 60 * 60 * 1000
        const val SHARE_DIRECTORY = "shared_backups"
    }
}
