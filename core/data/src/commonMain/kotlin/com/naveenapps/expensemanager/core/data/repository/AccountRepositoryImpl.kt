package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.data.mappers.toDomainModel
import com.naveenapps.expensemanager.core.data.mappers.toEntityModel
import com.naveenapps.expensemanager.core.database.dao.AccountDao
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountDeleteImpact
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.AccountRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AccountRepositoryImpl(
    private val accountDao: AccountDao,
    private val dispatchers: AppCoroutineDispatchers,
) : AccountRepository {

    override fun getAccounts(): Flow<List<Account>> {
        return accountDao.getAccounts().map { accounts ->
            return@map accounts.map { it.toDomainModel() }
        }
    }

    override suspend fun findAccount(accountId: String): Resource<Account> = withContext(dispatchers.io) {
        return@withContext try {
            val account = accountDao.findById(accountId)

            if (account != null) {
                Resource.Success(account.toDomainModel())
            } else {
                Resource.Error(NoSuchElementException("Account $accountId not found"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    override suspend fun addAccount(account: Account): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val response = accountDao.insert(account.toEntityModel())
            Resource.Success(response != -1L)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun updateAccount(account: Account): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val updated = accountDao.updateAppearance(
                id = account.id,
                iconName = account.storedIcon.name,
                iconBackgroundColor = account.storedIcon.backgroundColor,
                customImagePath = account.storedIcon.customImagePath,
                updatedOn = account.updatedOn,
            )
            Resource.Success(updated > 0)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun updateAllAccount(accounts: List<Account>): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            accountDao.updateSequences(accounts.associate { it.id to it.sequence })
            Resource.Success(true)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun deleteAccount(account: Account): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val response = accountDao.delete(account.toEntityModel())
            Resource.Success(response > 0)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun getAccountDeleteImpact(accountId: String): Resource<AccountDeleteImpact> = withContext(dispatchers.io) {
        return@withContext try {
            Resource.Success(
                AccountDeleteImpact(
                    transactionCount = accountDao.getTransactionCount(accountId),
                    isLastAccount = accountDao.getAccountCount() <= 1,
                ),
            )
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun setAccountArchived(accountId: String, archived: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val updated = accountDao.setArchived(accountId, archived, Clock.System.now())
            Resource.Success(updated > 0)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun hasTransactions(accountId: String): Boolean = withContext(dispatchers.io) {
        accountDao.hasTransactions(accountId)
    }
}
