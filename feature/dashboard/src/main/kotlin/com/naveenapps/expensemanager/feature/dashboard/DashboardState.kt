package com.naveenapps.expensemanager.feature.dashboard

import androidx.compose.runtime.Stable
import com.naveenapps.expensemanager.core.model.AccountUiModel
import com.naveenapps.expensemanager.core.model.Amount
import com.naveenapps.expensemanager.core.model.AutoBackupError
import com.naveenapps.expensemanager.core.model.CategoryTransactionState
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.DashboardSection
import com.naveenapps.expensemanager.core.model.DateRangeModel
import com.naveenapps.expensemanager.core.model.ExpenseFlowState
import com.naveenapps.expensemanager.core.model.RecurringTransaction
import com.naveenapps.expensemanager.core.model.ReminderTimeState
import com.naveenapps.expensemanager.core.model.TransactionUiItem

@Stable
data class DashboardState(
    /** The selected period; the screen builds its label (DateRangeText). */
    val transactionPeriod: DateRangeModel?,
    val expenseFlowState: ExpenseFlowState,
    val transactions: List<TransactionUiItem>,
    val homeBudgets: HomeBudgets = HomeBudgets(),
    val accounts: List<AccountUiModel>,
    /** Spending by category for the selected period (the categories card's Expense side). */
    val categoryTransactionState: CategoryTransactionState,
    /** Income by category for the selected period (the categories card's Income side). */
    val incomeCategoryTransactionState: CategoryTransactionState = CategoryTransactionState(
        totalAmount = Amount(0.0),
        pieChartData = emptyList(),
        categoryTransactions = emptyList(),
        categoryType = CategoryType.INCOME,
    ),
    val isCompactSummary: Boolean = false,
    /**
     * False only for a brand-new user who has never saved a transaction. Defaults to true so
     * the first-run card never flashes up for existing users while the count loads.
     */
    val hasCreatedTransaction: Boolean = true,
    /** Lifetime transactions created; the "Get started" checklist is only for new users. */
    val transactionCount: Int = 0,
    val hasCurrentMonthBudget: Boolean = false,
    // Defaults to true so the checklist never flashes in before the stored value loads.
    val isGettingStartedDismissed: Boolean = true,
    /** How the summary totals treated amounts in other currencies, or null if there were none. */
    val conversionNote: ConversionNote? = null,
    /** Set while automatic backups are failing and the warning isn't snoozed. */
    val backupWarning: AutoBackupError? = null,
    /** The "Upcoming" card: planned recurring entries, below the transactions. */
    val upcoming: UpcomingUi = UpcomingUi(),
    /** People & debts card: open totals, formatted; null when nothing is owed either way. */
    val debtTotals: DebtTotalsUi? = null,
    /** True once the debt totals have loaded, so the empty card can't flash up before them. */
    val debtsLoaded: Boolean = false,
    /**
     * Home's share banner is hidden until this time (epoch millis). Defaults to "never" so it
     * can't flash up before the stored value loads.
     */
    val shareBannerHiddenUntil: Long = Long.MAX_VALUE,
    /** The Home sections to show, in order (Customise dashboard; hidden sections left out). */
    val sectionOrder: List<DashboardSection> = DashboardSection.DEFAULT_ORDER,
    /** A dot on Home's bell: unread release notes or an insight since the centre was last opened. */
    val hasUnreadNotifications: Boolean = false,
    /**
     * "Daily reminders are off" banner may show (from the install's second day, not snoozed,
     * dismissed fewer than twice, no first-save reminder ask pending). The screen also needs
     * notifications to be blocked; see [showReminderBanner].
     */
    val reminderBannerEligible: Boolean = false,
    val isReminderOn: Boolean = true,
    /** Times the system permission dialog was requested; decides dialog vs Settings. */
    val notificationPermissionAsks: Int = 0,
    /**
     * Reminder time suggested from when the user usually logs (after a few saves), so the banner
     * can say "You usually log around 9:00 PM" and set the reminder for then. Null: not known yet.
     */
    val suggestedReminderTime: ReminderTimeState? = null,
) {
    /**
     * The reminders banner, given whether the app may post notifications right now. Only for
     * blocked notifications: someone who switched the reminder off in Settings chose that.
     */
    fun showReminderBanner(canNotify: Boolean): Boolean = reminderBannerEligible && !canNotify

    /** The bottom share banner: for users who've logged a few expenses, unless closed or shared. */
    fun showShareBanner(now: Long): Boolean = transactionCount >= SHARE_BANNER_MIN_TRANSACTIONS && now >= shareBannerHiddenUntil
}

/** Recommendations land better from people who've actually used the app for a while. */
internal const val SHARE_BANNER_MIN_TRANSACTIONS = 5

/** The next few recurring rules, soonest first, and what all rules add up to over [windowDays]. */
@Stable
data class UpcomingUi(
    val items: List<UpcomingItemUi> = emptyList(),
    /** Formatted totals over the window; null when nothing of that type is due. */
    val expenseDue: String? = null,
    val incomeDue: String? = null,
    val windowDays: Int = 30,
)

@Stable
data class UpcomingItemUi(
    val rule: RecurringTransaction,
    val amount: String,
)

enum class ConversionNote {
    /** Converted at today's fetched rate (not the rate at the time). */
    CURRENT_RATES,

    /** Converted at the user's own fixed rates. */
    FIXED_RATES,

    /** Conversion is disabled: each currency's total is shown on its own. */
    NOT_CONVERTED,
}

/** What the user will get back and what they owe, for Home's People & debts card. */
data class DebtTotalsUi(val toGet: String, val toGive: String)
