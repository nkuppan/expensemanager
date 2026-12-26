package com.naveenapps.expensemanager.core.notification

import com.naveenapps.expensemanager.core.designsystem.ui.utils.categoryNameText
import com.naveenapps.expensemanager.core.domain.usecase.budget.GetBudgetsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.debt.GetDebtBalancesUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.GetRecurringTransactionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.ProcessRecurringTransactionsUseCase
import com.naveenapps.expensemanager.core.domain.usecase.recurring.rulesAddedOn
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.foundation.toLocalDateIn
import com.naveenapps.expensemanager.core.foundation.toMonthAndYearKey
import com.naveenapps.expensemanager.core.foundation.toYearKey
import com.naveenapps.expensemanager.core.model.BudgetPeriod
import com.naveenapps.expensemanager.core.model.InsightKind
import com.naveenapps.expensemanager.core.model.ReminderBlock
import com.naveenapps.expensemanager.core.model.ReminderHealth
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.milliToDouble
import com.naveenapps.expensemanager.core.notification.plan.DueDebt
import com.naveenapps.expensemanager.core.notification.plan.ExpenseAt
import com.naveenapps.expensemanager.core.notification.plan.NotificationContent
import com.naveenapps.expensemanager.core.notification.plan.NotificationPlanInput
import com.naveenapps.expensemanager.core.notification.plan.NotificationPlanner
import com.naveenapps.expensemanager.core.notification.plan.NotificationRules
import com.naveenapps.expensemanager.core.notification.plan.NotificationText
import com.naveenapps.expensemanager.core.notification.plan.PlannedNotification
import com.naveenapps.expensemanager.core.notification.plan.UpcomingEntry
import com.naveenapps.expensemanager.core.notification.resources.Res
import com.naveenapps.expensemanager.core.notification.resources.auto_backup_failed_folder_body
import com.naveenapps.expensemanager.core.notification.resources.auto_backup_failed_title
import com.naveenapps.expensemanager.core.notification.resources.auto_backup_failed_write_body
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsParams
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.BudgetAlertTrigger
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.ReminderScheduler
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import com.naveenapps.expensemanager.core.repository.TransactionRepository
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSBundle
import platform.Foundation.NSDateComponents
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject

/**
 * Notifications on iOS (OpenSpec change add-ios-notifications, D1–D3). iOS can't run code at a set
 * time, so the shared [NotificationPlanner] plans the coming days and they are handed to
 * UNUserNotificationCenter ahead. The plan is made again when the app starts, comes back to the
 * foreground, and whenever what it reads changes (a save, a setting): ids are per kind and day,
 * so planning again replaces. Budget alerts are worked out right after a save, as Android's
 * worker does, and shown at once, also while the app is open (decided 24 Dec).
 */
@OptIn(FlowPreview::class)
class IosNotificationScheduler(
    private val reminderTimeRepository: ReminderTimeRepository,
    private val feedbackRepository: FeedbackRepository,
    private val transactionRepository: TransactionRepository,
    private val getRecurringTransactionsUseCase: GetRecurringTransactionsUseCase,
    private val getDebtBalancesUseCase: GetDebtBalancesUseCase,
    private val getBudgetsUseCase: GetBudgetsUseCase,
    private val getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val processRecurringTransactionsUseCase: ProcessRecurringTransactionsUseCase,
    private val analyticsRepository: AnalyticsRepository,
    private val text: NotificationText = IosNotificationText(),
    private val center: NotificationCenter = SystemNotificationCenter(),
) : ReminderScheduler,
    BudgetAlertTrigger {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val planLock = Mutex()
    private var budgetCheck: Job? = null
    private var foregroundObserver: Any? = null

    /**
     * Nothing is planned in the background before [start]: the app starts the scheduler at launch,
     * and a graph built without the app (tests) must not leave work running when it stops.
     */
    private var started = false

    private val _taps = MutableStateFlow<NotificationTap?>(null)

    /**
     * The last tapped notification not handled yet (OpenSpec change add-ios-notification-taps);
     * `SharedScreens.app()` opens quick add for the reminder once its `NavHost` is up, then calls
     * [tapHandled]. Kept as state so a tap that launched the app isn't lost before the UI exists.
     */
    val taps: StateFlow<NotificationTap?> = _taps.asStateFlow()

    fun tapHandled() {
        _taps.value = null
    }

    private fun onTapped(kind: String) {
        val tap = notificationTapFor(kind) ?: return
        if (tap.opensQuickAdd) {
            analyticsRepository.logEvent(AnalyticsEvents.REMINDER_OPENED, emptyMap())
            analyticsRepository.logEvent(
                AnalyticsEvents.QUICK_ADD_OPENED,
                mapOf(AnalyticsParams.SOURCE to NotificationOpenSource.REMINDER),
            )
        }
        _taps.value = tap
    }

    private fun launchIfStarted(block: suspend () -> Unit) {
        if (started) scope.launch { block() }
    }

    /** Called once by `SharedApp.start()`: logs due recurring entries, then keeps the plan current. */
    fun start() {
        if (started) return
        started = true
        center.showWhileOpen(onTap = ::onTapped)
        scope.launch {
            val created = runCatching { processRecurringTransactionsUseCase() }.getOrDefault(0)
            if (created > 0) {
                checkBudgetsSoon()
                analyticsRepository.logEvent(
                    AnalyticsEvents.RECURRING_GENERATED,
                    mapOf(AnalyticsParams.COUNT to created.toString(), AnalyticsParams.SOURCE to "app_start"),
                )
            }
            combine(
                listOf<Flow<Any?>>(
                    reminderTimeRepository.isReminderOn(),
                    reminderTimeRepository.getReminderTime(),
                    reminderTimeRepository.isUpcomingAlertOn(),
                    feedbackRepository.getLastActiveDay(),
                    transactionRepository.getAllTransaction(),
                    getRecurringTransactionsUseCase(),
                    getDebtBalancesUseCase(),
                    getCurrencyUseCase(),
                ),
            ) { values -> values.toList() }
                .debounce(PLAN_DEBOUNCE)
                .collect { replan() }
        }
        foregroundObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            name = UIApplicationWillEnterForegroundNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { _ -> scope.launch { replan() } }
    }

    /** Tests: stops the plan's collection so the graph can be started again. */
    fun stop() {
        started = false
        foregroundObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        foregroundObserver = null
        scope.cancel()
    }

    /** Works out the plan from the saved data and hands it to iOS, replacing what was pending. */
    suspend fun replan(now: kotlin.time.Instant = Clock.System.now()) = planLock.withLock {
        val plan = runCatching { plan(now) }.getOrElse { return@withLock }
        center.replace(plan)
    }

    internal suspend fun plan(now: kotlin.time.Instant): List<PlannedNotification> {
        val zone = TimeZone.currentSystemDefault()
        val time = reminderTimeRepository.getReminderTime().first()
        val currency = getCurrencyUseCase().first()
        fun format(amount: Double) = getFormattedAmountUseCase(amount, currency).amountString.orEmpty()
        val rules = getRecurringTransactionsUseCase().first()
        val debts = getDebtBalancesUseCase().first().filter { !it.isSettled && it.dueDate != null }
        val expenses = transactionRepository.getAllTransaction().firstOrNull().orEmpty()
            .filter { it.type == TransactionType.EXPENSE }
            .map { ExpenseAt(it.createdOn, it.amount.amount) }
        val input = NotificationPlanInput(
            reminderOn = reminderTimeRepository.isReminderOn().first(),
            reminderHour = time.hour,
            reminderMinute = time.minute,
            lastActiveDay = feedbackRepository.getLastActiveDay().first()?.let { kotlinx.datetime.LocalDate.fromEpochDays(it.toInt()) },
            upcomingAlertsOn = reminderTimeRepository.isUpcomingAlertOn().first(),
            upcomingOn = { day ->
                rulesAddedOn(rules, day, zone).map { rule ->
                    val formatted = format(rule.amount)
                    val name = rule.notes.ifBlank { rule.category?.let { categoryNameText(it.defaultKey, it.name) }.orEmpty() }
                    UpcomingEntry(name, if (rule.type == TransactionType.INCOME) "+$formatted" else formatted)
                }
            },
            debtsDueOn = { day ->
                debts.filter { it.dueDate?.toLocalDateIn(zone) == day }
                    .map { DueDebt(it.person.name, format(abs(it.balanceMilli).milliToDouble()), it.owesUser) }
            },
            expenses = expenses,
            formatAmount = ::format,
        )
        return NotificationPlanner.plan(now, zone, input, text)
    }

    override suspend fun setReminder() {
        if (started) replan()
    }

    override fun cancelReminder() = launchIfStarted { replan() }

    override fun scheduleUpcomingAlert() = launchIfStarted { replan() }

    override fun cancelUpcomingAlert() = launchIfStarted { replan() }

    override suspend fun checkAndRestartReminder() {
        if (started) replan()
    }

    override suspend fun reminderHealth(): ReminderHealth = ReminderHealth(
        lastRunAt = null,
        block = when {
            !reminderTimeRepository.isReminderOn().first() -> ReminderBlock.REMINDER_OFF
            !center.isAllowed() -> ReminderBlock.PERMISSION_DENIED
            else -> null
        },
        isBatteryOptimised = false,
    )

    /** As Android's budget check: a few seconds after a save, each threshold once per period. */
    override fun checkBudgetsSoon() {
        if (!started) return
        budgetCheck?.cancel()
        budgetCheck = scope.launch {
            delay(BUDGET_CHECK_DELAY)
            checkBudgets()
        }
    }

    internal suspend fun checkBudgets(now: kotlin.time.Instant = Clock.System.now()) {
        if (!center.isAllowed()) return
        val currentMonth = now.toMonthAndYearKey()
        val currentYear = now.toYearKey()
        val alreadySent = feedbackRepository.getSentBudgetAlerts().first()
        getBudgetsUseCase().first()
            .filter { budget ->
                when (budget.periodType) {
                    BudgetPeriod.MONTHLY -> budget.selectedMonth == currentMonth
                    BudgetPeriod.YEARLY -> budget.selectedMonth == currentYear
                }
            }
            .forEach { budget ->
                val threshold = NotificationRules.budgetThreshold(budget.percent) ?: return@forEach
                val key = NotificationRules.budgetAlertKey(budget.id, budget.selectedMonth, threshold)
                if (key in alreadySent) return@forEach
                val content = NotificationRules.budgetAlert(
                    budget.title,
                    threshold,
                    budget.transactionAmount.amountString.orEmpty(),
                    budget.amount.amountString.orEmpty(),
                    text,
                )
                feedbackRepository.addInsight(InsightKind.BUDGET_ALERT, content.title, content.body)
                center.showNow("budget-${budget.id}", BUDGET_ALERT_KIND, content)
                feedbackRepository.markBudgetAlertSent(key)
                if (threshold == NotificationRules.BUDGET_OVER_PERCENT) {
                    feedbackRepository.markBudgetAlertSent(
                        NotificationRules.budgetAlertKey(budget.id, budget.selectedMonth, NotificationRules.BUDGET_WARNING_PERCENT),
                    )
                }
                // Only that an alert was shown: how much of the budget is spent is the user's own.
                analyticsRepository.logEvent(AnalyticsEvents.BUDGET_ALERT_SHOWN, emptyMap())
            }
    }

    /**
     * "Automatic backup failed" (OpenSpec change add-ios-auto-backup), Android's texts; [folder]
     * picks the folder message. Shown once per run of failures by the caller, as on Android.
     */
    suspend fun showAutoBackupFailed(folder: Boolean) {
        val content = NotificationContent(
            title = getString(Res.string.auto_backup_failed_title),
            lines = listOf(getString(if (folder) Res.string.auto_backup_failed_folder_body else Res.string.auto_backup_failed_write_body)),
        )
        center.showNow(AUTO_BACKUP_FAILED_ID, AUTO_BACKUP_FAILED_KIND, content)
    }

    /** A backup worked again: the failure notification is out of date. */
    fun cancelAutoBackupFailed() = center.remove(AUTO_BACKUP_FAILED_ID)

    private companion object {
        val PLAN_DEBOUNCE = 500.milliseconds
        const val AUTO_BACKUP_FAILED_ID = "auto-backup-failed"
        val BUDGET_CHECK_DELAY = 5.seconds
    }
}

/** UNUserNotificationCenter behind an interface, so the tests can see what was planned. */
interface NotificationCenter {
    suspend fun isAllowed(): Boolean

    /** Makes [plan] what's pending: same ids are replaced, ids of ours not in it are removed. */
    suspend fun replace(plan: List<PlannedNotification>)

    suspend fun showNow(id: String, kind: String, content: NotificationContent)

    /** Removes a delivered or pending notification. */
    fun remove(id: String)

    /** Shows banners while the app is open, and reports each tapped notification's kind. */
    fun showWhileOpen(onTap: (kind: String) -> Unit)
}

class SystemNotificationCenter : NotificationCenter {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    /** A test binary has no app bundle, and UNUserNotificationCenter throws without one. */
    private val available: Boolean = NSBundle.mainBundle.bundleIdentifier != null

    /** Kept: the center holds its delegate weakly. */
    private var delegate: NSObject? = null

    override suspend fun isAllowed(): Boolean = available && suspendCancellableCoroutine { continuation ->
        center.getNotificationSettingsWithCompletionHandler { settings ->
            val status = settings?.authorizationStatus
            continuation.resume(
                status == UNAuthorizationStatusAuthorized ||
                    status == UNAuthorizationStatusProvisional ||
                    status == UNAuthorizationStatusEphemeral,
            )
        }
    }

    override suspend fun replace(plan: List<PlannedNotification>) {
        if (!available) return
        val planned = plan.map { it.id }.toSet()
        val pending = suspendCancellableCoroutine { continuation ->
            center.getPendingNotificationRequestsWithCompletionHandler { requests ->
                continuation.resume(requests.orEmpty().mapNotNull { (it as? UNNotificationRequest)?.identifier })
            }
        }
        val stale = pending.filter { id -> PLANNED_PREFIXES.any { id.startsWith(it) } && id !in planned }
        if (stale.isNotEmpty()) center.removePendingNotificationRequestsWithIdentifiers(stale)
        plan.forEach { notification ->
            val local = notification.at.toLocalDateTime(TimeZone.currentSystemDefault())
            val components = NSDateComponents().apply {
                year = local.year.toLong()
                month = local.month.ordinal.toLong() + 1
                day = local.day.toLong()
                hour = local.hour.toLong()
                minute = local.minute.toLong()
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
            center.addNotificationRequest(
                UNNotificationRequest.requestWithIdentifier(notification.id, content(notification.kind.name, notification.content), trigger),
                withCompletionHandler = null,
            )
        }
    }

    override suspend fun showNow(id: String, kind: String, content: NotificationContent) {
        if (!available) return
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(1.0, repeats = false)
        center.addNotificationRequest(
            UNNotificationRequest.requestWithIdentifier(id, content(kind, content), trigger),
            withCompletionHandler = null,
        )
    }

    override fun remove(id: String) {
        if (!available) return
        center.removePendingNotificationRequestsWithIdentifiers(listOf(id))
        center.removeDeliveredNotificationsWithIdentifiers(listOf(id))
    }

    override fun showWhileOpen(onTap: (kind: String) -> Unit) {
        if (!available) return
        val presenter = ForegroundPresenter(onTap)
        delegate = presenter
        center.delegate = presenter
    }

    private fun content(kind: String, content: NotificationContent) = UNMutableNotificationContent().apply {
        setTitle(content.title)
        setBody(listOf(content.body, content.summary).filter { it.isNotBlank() }.joinToString("\n"))
        setThreadIdentifier(kind)
        // What a tap does (notificationTapFor) is decided by the kind.
        setUserInfo(mapOf<Any?, Any?>(KIND_KEY to kind))
        setSound(UNNotificationSound.defaultSound)
    }

    private companion object {
        val PLANNED_PREFIXES = listOf("reminder-", "weekly-", "upcoming-", "debt-")
        const val KIND_KEY = "kind"
    }
}

/**
 * Shows notifications as banners while the app is open too, like Android (decided 24 Dec), and
 * passes a tapped notification's kind on (change add-ios-notification-taps).
 */
private class ForegroundPresenter(private val onTap: (kind: String) -> Unit) :
    NSObject(),
    UNUserNotificationCenterDelegateProtocol {

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        val kind = didReceiveNotificationResponse.notification.request.content.userInfo["kind"] as? String
        if (kind != null) onTap(kind)
        withCompletionHandler()
    }

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
    ) {
        withCompletionHandler(UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionList or UNNotificationPresentationOptionSound)
    }
}
