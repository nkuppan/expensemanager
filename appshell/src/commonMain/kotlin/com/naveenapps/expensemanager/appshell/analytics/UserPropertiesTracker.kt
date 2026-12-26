package com.naveenapps.expensemanager.appshell.analytics

import com.naveenapps.expensemanager.core.model.ThemeMode
import com.naveenapps.expensemanager.core.repository.AccountRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.BudgetRepository
import com.naveenapps.expensemanager.core.repository.CurrencyRepository
import com.naveenapps.expensemanager.core.repository.FeedbackRepository
import com.naveenapps.expensemanager.core.repository.ReminderTimeRepository
import com.naveenapps.expensemanager.core.repository.ThemeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

/**
 * Keeps Analytics user properties in step with how the user uses the app, so every event can
 * be split by behaviour: e.g. retention of users with the reminder on vs off, or the Add-screen
 * drop for people with one account vs several. Values are coarse buckets and choices, never
 * amounts or names. Started once per process; [refresh] re-reads what has no stream (the
 * notification permission, placed widgets, app language) when the app comes to the front.
 * Shared by Android and iOS (OpenSpec change add-ios-user-properties); [platform] answers what
 * only the platform knows.
 */
class UserPropertiesTracker(
    private val platform: UserPropertiesPlatform,
    private val analyticsRepository: AnalyticsRepository,
    private val feedbackRepository: FeedbackRepository,
    private val reminderTimeRepository: ReminderTimeRepository,
    private val budgetRepository: BudgetRepository,
    private val accountRepository: AccountRepository,
    private val themeRepository: ThemeRepository,
    private val currencyRepository: CurrencyRepository,
) {

    private val refreshTick = MutableStateFlow(0)

    fun start(scope: CoroutineScope) {
        feedbackRepository.getTransactionCreatedCount()
            .map { transactionsBucket(it) }
            .distinctUntilChanged()
            .onEach { set(TRANSACTIONS_LOGGED, it) }
            .catch { }
            .launchIn(scope)

        // On only when it can actually arrive: switched on and notifications allowed.
        combine(reminderTimeRepository.isReminderOn(), refreshTick) { on, _ ->
            on && runCatching { platform.notificationsAllowed() }.getOrDefault(false)
        }
            .distinctUntilChanged()
            .onEach { set(REMINDER_ON, it.toString()) }
            .catch { }
            .launchIn(scope)

        budgetRepository.getBudgets()
            .map { it.isNotEmpty() }
            .distinctUntilChanged()
            .onEach { set(HAS_BUDGET, it.toString()) }
            .catch { }
            .launchIn(scope)

        accountRepository.getAccounts()
            .map { accountsBucket(it.size) }
            .distinctUntilChanged()
            .onEach { set(ACCOUNT_COUNT, it) }
            .catch { }
            .launchIn(scope)

        themeRepository.getSelectedTheme()
            .map { themeName(it.mode.storedValue) }
            .distinctUntilChanged()
            .onEach { set(APP_THEME, it) }
            .catch { }
            .launchIn(scope)

        currencyRepository.getSelectedCurrency()
            .map { it.code.ifBlank { it.name } }
            .distinctUntilChanged()
            .onEach { set(CURRENCY_CODE, it) }
            .catch { }
            .launchIn(scope)

        refreshTick
            .onEach {
                runCatching { platform.widgetPlaced() }.getOrNull()?.let { set(WIDGET_PLACED, it.toString()) }
                set(APP_LANGUAGE, runCatching { platform.appLanguage() }.getOrNull() ?: LANGUAGE_SYSTEM)
            }
            .catch { }
            .launchIn(scope)
    }

    /** The app came to the front: re-read the permission, widgets and language. */
    fun refresh() {
        refreshTick.value++
    }

    private fun set(name: String, value: String) {
        analyticsRepository.setUserProperty(name, value)
    }

    companion object {
        const val TRANSACTIONS_LOGGED = "transactions_logged"
        const val REMINDER_ON = "reminder_on"
        const val HAS_BUDGET = "has_budget"
        const val WIDGET_PLACED = "widget_placed"
        const val ACCOUNT_COUNT = "accounts"
        const val APP_THEME = "app_theme"
        const val APP_LANGUAGE = "app_language"
        const val CURRENCY_CODE = "currency_code"

        /** [APP_LANGUAGE] when the app follows the phone's language. */
        const val LANGUAGE_SYSTEM = "system"

        /** Transactions saved on this install, in buckets: 0, 1, 2-5, 6-20, 21-100, 100+. */
        fun transactionsBucket(count: Int): String = when {
            count <= 0 -> "0"
            count == 1 -> "1"
            count <= 5 -> "2-5"
            count <= 20 -> "6-20"
            count <= 100 -> "21-100"
            else -> "100+"
        }

        /** Accounts: 1, 2, 3, 4, 5+ (0 only before setup). */
        fun accountsBucket(count: Int): String = if (count >= 5) "5+" else count.coerceAtLeast(0).toString()

        /** The theme's stored value (Android's AppCompatDelegate night modes) as a readable name. */
        fun themeName(mode: Int): String = when (mode) {
            ThemeMode.LIGHT.storedValue -> "light"
            ThemeMode.DARK.storedValue -> "dark"
            ThemeMode.BATTERY_SAVER.storedValue -> "battery"
            ThemeMode.SYSTEM.storedValue -> "system"
            else -> "other"
        }
    }
}

/** What only the platform knows, for [UserPropertiesTracker]. */
interface UserPropertiesPlatform {
    /** Notifications can reach the user (permission granted). */
    suspend fun notificationsAllowed(): Boolean

    /** A home-screen widget is placed, or null where the platform has none. */
    suspend fun widgetPlaced(): Boolean?

    /** The language chosen for the app, or [UserPropertiesTracker.LANGUAGE_SYSTEM] when it follows the phone. */
    fun appLanguage(): String
}
