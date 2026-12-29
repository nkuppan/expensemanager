package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.datastore.SettingsDataStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.DashboardSection
import com.naveenapps.expensemanager.core.model.LandingPage
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SettingsRepositoryImpl(
    private val dataStore: SettingsDataStore,
    private val dispatchers: AppCoroutineDispatchers,
) : SettingsRepository {
    override fun getTransactionTypes(): Flow<List<TransactionType>?> = dataStore.getTransactionType()

    override suspend fun setTransactionTypes(transactionTypes: List<TransactionType>?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setTransactionType(transactionTypes)
        return@withContext Resource.Success(true)
    }

    override fun getAccounts(): Flow<List<String>?> = dataStore.getAccounts()

    override suspend fun setAccounts(accounts: List<String>?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAccounts(accounts)
        return@withContext Resource.Success(true)
    }

    override fun getCategories(): Flow<List<String>?> = dataStore.getCategories()

    override suspend fun setCategories(categories: List<String>?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setCategories(categories)
        return@withContext Resource.Success(true)
    }

    override fun getTags(): Flow<List<String>?> = dataStore.getTags()

    override suspend fun setTags(tags: List<String>?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setTags(tags)
        return@withContext Resource.Success(true)
    }

    override fun isPreloaded(): Flow<Boolean> = dataStore.isPreloaded()

    override suspend fun setPreloaded(preloaded: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setPreloaded(preloaded)
        return@withContext Resource.Success(true)
    }

    override fun isOnboardingCompleted(): Flow<Boolean> = dataStore.isOnboardingCompleted()

    override suspend fun setOnboardingCompleted(isOnboardingCompleted: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setOnboardingCompleted(isOnboardingCompleted)
        return@withContext Resource.Success(true)
    }

    override fun getDefaultAccount(): Flow<String?> = dataStore.getDefaultAccount()

    override suspend fun setDefaultAccount(accountId: String): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDefaultAccount(accountId)
        return@withContext Resource.Success(true)
    }

    override fun getDefaultExpenseCategory(): Flow<String?> = dataStore.getDefaultExpenseCategory()

    override suspend fun setDefaultExpenseCategory(categoryId: String): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDefaultExpenseCategory(categoryId)
        return@withContext Resource.Success(true)
    }

    override fun getDefaultIncomeCategory(): Flow<String?> = dataStore.getDefaultIncomeCategory()

    override suspend fun setDefaultIncomeCategory(categoryId: String): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDefaultIncomeCategory(categoryId)
        return@withContext Resource.Success(true)
    }

    override fun getHomeSummaryCompact(): Flow<Boolean> = dataStore.getHomeSummaryCompact()

    override suspend fun setHomeSummaryCompact(compact: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setHomeSummaryCompact(compact)
        return@withContext Resource.Success(true)
    }

    override fun getLandingPage(): Flow<LandingPage> = dataStore.getLandingPage().map { LandingPage.fromStored(it) }

    override suspend fun setLandingPage(page: LandingPage): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setLandingPage(page.name)
        return@withContext Resource.Success(true)
    }

    override fun getDashboardOrder(): Flow<List<DashboardSection>> = dataStore.getDashboardOrder().map { DashboardSection.fromStored(it) }

    override suspend fun setDashboardOrder(order: List<DashboardSection>): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDashboardOrder(order.map { it.name })
        return@withContext Resource.Success(true)
    }

    override fun getDashboardHiddenSections(): Flow<Set<DashboardSection>> = dataStore.getDashboardHidden().map { DashboardSection.hiddenFromStored(it) }

    override suspend fun setDashboardHiddenSections(hidden: Set<DashboardSection>): Resource<Boolean> = withContext(dispatchers.io) {
        // Stored in declaration order so the value doesn't depend on the set's iteration order.
        dataStore.setDashboardHidden(DashboardSection.entries.filter { it in hidden }.map { it.name })
        return@withContext Resource.Success(true)
    }

    override fun isAppLockEnabled(): Flow<Boolean> = dataStore.isAppLockEnabled()

    override suspend fun setAppLockEnabled(enabled: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAppLockEnabled(enabled)
        return@withContext Resource.Success(true)
    }

    override fun isScreenshotBlocked(): Flow<Boolean> = dataStore.isScreenshotBlocked()

    override suspend fun setScreenshotBlocked(blocked: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setScreenshotBlocked(blocked)
        return@withContext Resource.Success(true)
    }

    override fun isAutoOpenCalculator(): Flow<Boolean> = dataStore.isAutoOpenCalculator()

    override suspend fun setAutoOpenCalculator(enabled: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAutoOpenCalculator(enabled)
        return@withContext Resource.Success(true)
    }
}
