package com.naveenapps.expensemanager.core.repository

import com.naveenapps.expensemanager.core.model.DashboardSection
import com.naveenapps.expensemanager.core.model.LandingPage
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun getTransactionTypes(): Flow<List<TransactionType>?>

    suspend fun setTransactionTypes(transactionTypes: List<TransactionType>?): Resource<Boolean>

    fun getAccounts(): Flow<List<String>?>

    suspend fun setAccounts(accounts: List<String>?): Resource<Boolean>

    fun getCategories(): Flow<List<String>?>

    suspend fun setCategories(categories: List<String>?): Resource<Boolean>

    /**
     * Ids of the tags picked in the filter; empty when not filtering by tag. May still hold a
     * deleted tag, so read the filter through GetSelectedTagsUseCase.
     */
    fun getTags(): Flow<List<String>?>

    suspend fun setTags(tags: List<String>?): Resource<Boolean>

    fun isPreloaded(): Flow<Boolean>

    suspend fun setPreloaded(preloaded: Boolean): Resource<Boolean>

    fun isOnboardingCompleted(): Flow<Boolean>

    suspend fun setOnboardingCompleted(isOnboardingCompleted: Boolean): Resource<Boolean>

    fun getDefaultAccount(): Flow<String?>

    suspend fun setDefaultAccount(accountId: String): Resource<Boolean>

    fun getDefaultExpenseCategory(): Flow<String?>

    suspend fun setDefaultExpenseCategory(categoryId: String): Resource<Boolean>

    fun getDefaultIncomeCategory(): Flow<String?>

    suspend fun setDefaultIncomeCategory(categoryId: String): Resource<Boolean>

    fun getHomeSummaryCompact(): Flow<Boolean>

    suspend fun setHomeSummaryCompact(compact: Boolean): Resource<Boolean>

    /** The bottom-bar tab the app opens on; Home until the user picks another. */
    fun getLandingPage(): Flow<LandingPage>

    suspend fun setLandingPage(page: LandingPage): Resource<Boolean>

    /** Home's section order (Customise dashboard); the default order until the user changes it. */
    fun getDashboardOrder(): Flow<List<DashboardSection>>

    suspend fun setDashboardOrder(order: List<DashboardSection>): Resource<Boolean>

    /** Home's sections the user hid (Customise dashboard); none until the user hides one. */
    fun getDashboardHiddenSections(): Flow<Set<DashboardSection>>

    suspend fun setDashboardHiddenSections(hidden: Set<DashboardSection>): Resource<Boolean>

    fun isAppLockEnabled(): Flow<Boolean>

    suspend fun setAppLockEnabled(enabled: Boolean): Resource<Boolean>

    /** Blocks screenshots and screen recording of the app (and its recent-apps preview). */
    fun isScreenshotBlocked(): Flow<Boolean>

    suspend fun setScreenshotBlocked(blocked: Boolean): Resource<Boolean>

    /** Whether the calculator opens automatically when creating a new transaction. */
    fun isAutoOpenCalculator(): Flow<Boolean>

    suspend fun setAutoOpenCalculator(enabled: Boolean): Resource<Boolean>
}
