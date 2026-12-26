package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.data.repository.IosAutoBackupRepository
import com.naveenapps.expensemanager.core.model.AutoBackupResult
import com.naveenapps.expensemanager.core.notification.IosNotificationScheduler
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import platform.BackgroundTasks.BGProcessingTask
import platform.BackgroundTasks.BGProcessingTaskRequest
import platform.BackgroundTasks.BGTaskScheduler
import platform.Foundation.NSDate
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.dateWithTimeIntervalSinceNow
import platform.UIKit.UIApplicationWillEnterForegroundNotification

/**
 * When automatic backups run on iOS (OpenSpec change add-ios-auto-backup, design D1): from a
 * `BGProcessingTask` when iOS allows it, and, as the reliable path, at launch and on return to the
 * foreground when one is overdue. A failure is notified once per run of failures, as Android's
 * worker does.
 */
@OptIn(ExperimentalForeignApi::class)
internal class IosAutoBackupRunner(
    private val repository: IosAutoBackupRepository,
    private val notifications: IosNotificationScheduler,
    private val analytics: AnalyticsRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var foregroundObserver: Any? = null

    /** Only the app starts it: a test binary has no Info.plist entry for the background task. */
    private var started = false

    /** Registers the background task (before launch finishes) and runs an overdue backup now. */
    fun start() {
        started = true
        if (!registered) {
            // A task identifier may only be registered once per process (a restore restarts the graph).
            registered = BGTaskScheduler.sharedScheduler.registerForTaskWithIdentifier(TASK_ID, usingQueue = null) { task ->
                val processing = task as? BGProcessingTask ?: return@registerForTaskWithIdentifier
                val job = current?.scope?.launch {
                    current?.runIfDue("background")
                    current?.schedule()
                    processing.setTaskCompletedWithSuccess(true)
                }
                processing.expirationHandler = { job?.cancel() }
            }
        }
        current = this
        scope.launch {
            runIfDue("app_open")
            schedule()
        }
        foregroundObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            name = UIApplicationWillEnterForegroundNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { _ -> scope.launch { runIfDue("app_open") } }
    }

    fun stop() {
        started = false
        foregroundObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        foregroundObserver = null
        if (current === this) current = null
        scope.cancel()
    }

    /** The schedule changed (Auto backup screen): ask iOS for the next run, or cancel it. */
    fun reschedule() {
        if (started) scope.launch { schedule() }
    }

    private suspend fun runIfDue(source: String) {
        when (val result = repository.backupIfDue()) {
            AutoBackupResult.SUCCESS -> {
                notifications.cancelAutoBackupFailed()
                analytics.logEvent(AnalyticsEvents.AUTO_BACKUP_COMPLETED, mapOf(AnalyticsParams.SOURCE to source))
            }

            AutoBackupResult.SKIPPED -> Unit

            AutoBackupResult.FOLDER_UNAVAILABLE, AutoBackupResult.FAILED -> {
                analytics.logEvent(
                    AnalyticsEvents.AUTO_BACKUP_FAILED,
                    mapOf(AnalyticsParams.SOURCE to source, AnalyticsParams.REASON to result.name.lowercase()),
                )
                if (!repository.getSettings().first().isFailureNotified) {
                    notifications.showAutoBackupFailed(folder = result == AutoBackupResult.FOLDER_UNAVAILABLE)
                    repository.markFailureNotified()
                }
            }
        }
    }

    /** Asks iOS for a background run when the next backup is due (it may run later, or not at all). */
    private suspend fun schedule() {
        val settings = repository.getSettings().first()
        BGTaskScheduler.sharedScheduler.cancelTaskRequestWithIdentifier(TASK_ID)
        if (!settings.isEnabled) return
        val dueIn = settings.lastAutoBackupAt?.let { last ->
            val due = last + settings.frequency.intervalDays * DAY_MILLIS
            ((due - kotlin.time.Clock.System.now().toEpochMilliseconds()) / 1000.0).coerceAtLeast(0.0)
        } ?: 0.0
        val request = BGProcessingTaskRequest(TASK_ID).apply {
            requiresNetworkConnectivity = false
            requiresExternalPower = false
            earliestBeginDate = NSDate.dateWithTimeIntervalSinceNow(dueIn)
        }
        BGTaskScheduler.sharedScheduler.submitTaskRequest(request, null)
    }

    companion object {
        /** In Info.plist's `BGTaskSchedulerPermittedIdentifiers` (iosApp/project.yml). */
        const val TASK_ID = "com.naveenapps.expensemanager.autobackup"
        private const val DAY_MILLIS = 24L * 60 * 60 * 1000
        private var registered = false

        /** The runner of the current graph, for the background task registered once. */
        private var current: IosAutoBackupRunner? = null
    }
}
