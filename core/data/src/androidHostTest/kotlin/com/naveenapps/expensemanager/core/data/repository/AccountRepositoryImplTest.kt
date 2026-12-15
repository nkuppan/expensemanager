package com.naveenapps.expensemanager.core.data.repository

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.database.dao.AccountDao
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountDeleteImpact
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.AccountRepository
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import com.naveenapps.expensemanager.core.testing.FAKE_ACCOUNT
import com.naveenapps.expensemanager.core.testing.FAKE_SECOND_ACCOUNT
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class AccountRepositoryImplTest : BaseCoroutineTest() {

    private lateinit var accountDao: AccountDao

    private lateinit var database: ExpenseManagerDatabase

    private lateinit var accountRepository: AccountRepository

    override fun onCreate() {
        super.onCreate()

        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ExpenseManagerDatabase::class.java,
        ).setDriver(AndroidSQLiteDriver()).allowMainThreadQueries().build()

        accountDao = database.accountDao()

        accountRepository = AccountRepositoryImpl(
            accountDao,
            AppCoroutineDispatchers(
                testCoroutineDispatcher.dispatcher,
                testCoroutineDispatcher.dispatcher,
                testCoroutineDispatcher.dispatcher,
            ),
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        database.close()
    }

    @Test
    fun checkDatabaseObject() {
        Truth.assertThat(database).isNotNull()
        Truth.assertThat(accountDao).isNotNull()
    }

    @Test
    fun checkInsertSuccessCase() = runTest {
        addAccountAndAssert(FAKE_ACCOUNT)
    }

    /*@Test
    fun checkInsertWithErrorCase() = runTest {

        whenever(accountDao.insert(any())).thenThrow(IllegalArgumentException(""))

        val result = accountRepository.addAccount(FAKE_ACCOUNT)
        Truth.assertThat(result).isNotNull()
        Truth.assertThat(result).isInstanceOf(Resource.Error::class.java)
        val exception = (result as Resource.Error).exception
        Truth.assertThat(exception).isNotNull()
    }*/

    @Test
    fun checkDeleteSuccessCase() = runTest {
        addAccountAndAssert(FAKE_ACCOUNT)
        deleteAccountAndAssert(FAKE_ACCOUNT)
    }

    @Test
    fun checkFindByIdSuccessCase() = runTest {
        addAccountAndAssert(FAKE_ACCOUNT)
        findAccountAndAssert(FAKE_ACCOUNT.id)
    }

    @Test
    fun checkGetAllAccountSuccessCase() = runTest {
        addAccountAndAssert(FAKE_ACCOUNT)
        findAccountAndAssert(FAKE_ACCOUNT.id)
    }

    @Test
    fun checkGetAllAccountFlowAfterInsertCase() = runTest {
        accountRepository.getAccounts().test {
            val data = awaitItem()
            Truth.assertThat(data).isEmpty()

            addAccountAndAssert(FAKE_ACCOUNT)

            val secondItem = awaitItem()
            Truth.assertThat(secondItem).isNotEmpty()
            val firstItem = secondItem.first()
            Truth.assertThat(firstItem).isNotNull()
            Truth.assertThat(firstItem.id).isEqualTo(FAKE_ACCOUNT.id)

            deleteAccountAndAssert(FAKE_ACCOUNT)
            val newData = awaitItem()
            Truth.assertThat(newData).isEmpty()
        }
    }

    @Test
    fun checkFindAccountErrorCase() = runTest {
        val newResult = accountRepository.findAccount("Unknown id")
        Truth.assertThat(newResult).isNotNull()
        Truth.assertThat(newResult).isInstanceOf(Resource.Error::class.java)
        val foundData = (newResult as Resource.Error).exception
        Truth.assertThat(foundData).isNotNull()
    }

    @Test
    fun checkDeleteAccountErrorCase() = runTest {
        val newResult = accountRepository.deleteAccount(FAKE_ACCOUNT)
        Truth.assertThat(newResult).isNotNull()
        Truth.assertThat(newResult).isInstanceOf(Resource.Success::class.java)
        val foundData = (newResult as Resource.Success).data
        Truth.assertThat(foundData).isFalse()
    }

    @Test
    fun checkUpdateAllAccountErrorCase() = runTest {
        val newResult = accountRepository.updateAllAccount(listOf(FAKE_ACCOUNT))
        Truth.assertThat(newResult).isNotNull()
        Truth.assertThat(newResult).isInstanceOf(Resource.Success::class.java)
        val foundData = (newResult as Resource.Success).data
        Truth.assertThat(foundData).isTrue()
    }

    @Test
    fun checkUpdateCase() = runTest {
        addAccountAndAssert(FAKE_ACCOUNT)
        val name = "New"
        val fakeInsert = FAKE_ACCOUNT.copy(name = name)

        val newResult = accountRepository.updateAccount(fakeInsert)
        Truth.assertThat(newResult).isNotNull()
        Truth.assertThat(newResult).isInstanceOf(Resource.Success::class.java)
        val data = (newResult as Resource.Success).data
        Truth.assertThat(data).isNotNull()
        Truth.assertThat(data).isTrue()

        findAccountAndAssert(FAKE_ACCOUNT.id)
    }

    private suspend fun findAccountAndAssert(accountId: String) {
        val newResult = accountRepository.findAccount(accountId)
        Truth.assertThat(newResult).isNotNull()
        Truth.assertThat(newResult).isInstanceOf(Resource.Success::class.java)
        val foundData = (newResult as Resource.Success).data
        Truth.assertThat(foundData).isNotNull()
        Truth.assertThat(foundData.id).isEqualTo(accountId)
    }

    @Test
    fun deleteImpactFlagsTheLastAccount() = runTest {
        addAccountAndAssert(FAKE_ACCOUNT)

        val single = accountRepository.getAccountDeleteImpact(FAKE_ACCOUNT.id)
        Truth.assertThat((single as Resource.Success).data)
            .isEqualTo(AccountDeleteImpact(transactionCount = 0, isLastAccount = true))

        addAccountAndAssert(FAKE_SECOND_ACCOUNT)

        val two = accountRepository.getAccountDeleteImpact(FAKE_ACCOUNT.id)
        Truth.assertThat((two as Resource.Success).data.isLastAccount).isFalse()
    }

    private suspend fun addAccountAndAssert(account: Account) {
        val result = accountRepository.addAccount(account)
        Truth.assertThat(result).isNotNull()
        Truth.assertThat(result).isInstanceOf(Resource.Success::class.java)
        val data = (result as Resource.Success).data
        Truth.assertThat(data).isNotNull()
        Truth.assertThat(data).isTrue()
    }

    private suspend fun deleteAccountAndAssert(account: Account) {
        val result = accountRepository.deleteAccount(account)
        Truth.assertThat(result).isNotNull()
        Truth.assertThat(result).isInstanceOf(Resource.Success::class.java)
        val data = (result as Resource.Success).data
        Truth.assertThat(data).isNotNull()
        Truth.assertThat(data).isTrue()
    }
}
