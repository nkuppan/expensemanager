package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.model.AutoBackupFrequency
import com.naveenapps.expensemanager.core.model.AutoBackupResult
import com.naveenapps.expensemanager.core.model.AutoBackupSettings
import com.naveenapps.expensemanager.core.model.BackupFile
import com.naveenapps.expensemanager.core.model.BackupKind
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.ContactRepository
import com.naveenapps.expensemanager.core.repository.ImageStorageRepository
import com.naveenapps.expensemanager.core.repository.SharedReceipt
import com.naveenapps.expensemanager.core.repository.SharedReceiptRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// Placeholders for the services Android implements with Firebase, Play, WorkManager and its files,
// so shared ViewModels resolve on iOS (OpenSpec change make-transaction-form-multiplatform, design
// D6). They send nothing, ask for nothing and store nothing on disk. Phase 4 replaces each with the
// real iOS service.

/** No analytics on iOS yet: every event is dropped. */
internal class IosAnalyticsRepository : AnalyticsRepository {
    override fun trackAppOpenEvent() = Unit

    override fun logEvent(eventName: String, params: Map<String, String>) = Unit

    override fun setCurrentScreen(screenName: String) = Unit

    override fun setUserProperties() = Unit

    override fun setUserProperty(name: String, value: String?) = Unit
}

/** Nothing is shared into the app on iOS yet (no share extension). */
internal class IosSharedReceiptRepository : SharedReceiptRepository {
    override fun put(receipt: SharedReceipt) = Unit

    override fun take(): SharedReceipt? = null
}

/**
 * No photos or attachments on iOS in v1 (decided 14 Dec): the shared screens hide them, so saving
 * is never reached; deleting has nothing to delete.
 */
internal class IosImageStorageRepository : ImageStorageRepository {
    override fun createImageCaptureUri(): String = throw UnsupportedOperationException("No camera on iOS yet")

    override suspend fun saveCategoryImage(sourceUri: String): String? = null

    override fun deleteCategoryImage(path: String) = Unit

    override suspend fun saveAccountImage(sourceUri: String): String? = null

    override fun deleteAccountImage(path: String) = Unit

    override suspend fun saveTransactionAttachment(sourceUri: String): String? = null

    override fun deleteTransactionAttachment(path: String) = Unit
}

/** No backups on iOS yet (Phase 4): automatic backup is off and there is nothing to list. */
internal class IosAutoBackupRepository : AutoBackupRepository {
    override fun getSettings(): Flow<AutoBackupSettings> = flowOf(AutoBackupSettings())

    override suspend fun setEnabled(enabled: Boolean) = Unit

    override suspend fun setFrequency(frequency: AutoBackupFrequency) = Unit

    override suspend fun setFolder(treeUri: String): Boolean = false

    override suspend fun backupNow(kind: BackupKind): AutoBackupResult = AutoBackupResult.SKIPPED

    override suspend fun getBackups(): List<BackupFile> = emptyList()

    override suspend fun prepareShare(backup: BackupFile, passphrase: String?): String? = null

    override suspend fun snoozeFailureWarning(untilMillis: Long) = Unit

    override suspend fun markFailureNotified() = Unit
}

/**
 * iOS's contact picker hands the name to the screen directly (DebtEntryAction.ContactNamePicked),
 * so there is no contact to read here.
 */
internal class IosContactRepository : ContactRepository {
    override suspend fun displayName(contactUri: String): String? = null
}
