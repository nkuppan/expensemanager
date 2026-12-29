package com.naveenapps.expensemanager.core.data.repository

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.data.mappers.toEntityModel
import com.naveenapps.expensemanager.core.database.ExpenseManagerDatabase
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.Tag
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import com.naveenapps.expensemanager.core.testing.FAKE_ACCOUNT
import com.naveenapps.expensemanager.core.testing.FAKE_CATEGORY
import com.naveenapps.expensemanager.core.testing.FAKE_EXPENSE_TRANSACTION
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class TagRepositoryImplTest : BaseCoroutineTest() {

    private lateinit var database: ExpenseManagerDatabase
    private lateinit var repository: TagRepositoryImpl

    override fun onCreate() {
        super.onCreate()
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ExpenseManagerDatabase::class.java,
        ).setDriver(AndroidSQLiteDriver()).allowMainThreadQueries().build()
        repository = TagRepositoryImpl(
            database.tagDao(),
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

    private fun tag(id: String, name: String) = Tag(
        id = id,
        name = name,
        createdOn = Instant.fromEpochMilliseconds(0),
        updatedOn = Instant.fromEpochMilliseconds(0),
    )

    private suspend fun add(id: String, name: String): Tag = (repository.addTag(tag(id, name)) as Resource.Success).data

    @Test
    fun addingANameThatExistsReturnsTheExistingTag() = runTest {
        add("1", "Ärzte")

        assertThat(add("2", "ärzte").id).isEqualTo("1")
        assertThat(repository.getTags().first().map { it.name }).containsExactly("Ärzte")
    }

    @Test
    fun renamingRefusesAnotherTagsNameButAllowsAChangeOfCase() = runTest {
        add("1", "Trip")
        add("2", "Office")

        assertThat((repository.renameTag("2", "TRIP") as Resource.Success).data).isFalse()
        assertThat((repository.renameTag("1", "TRIP") as Resource.Success).data).isTrue()
        assertThat(repository.getTags().first().map { it.name }).containsExactly("Office", "TRIP").inOrder()
    }

    @Test
    fun usageCountsTransactionsAndIncludesUnusedTags() = runTest {
        val trip = add("1", "Trip")
        add("2", "Office")
        database.accountDao().insert(FAKE_ACCOUNT.toEntityModel())
        database.categoryDao().insert(FAKE_CATEGORY.toEntityModel())
        listOf("a", "b").forEach { id ->
            database.transactionDao().insertTransaction(
                transactionEntity = FAKE_EXPENSE_TRANSACTION.copy(id = id).toEntityModel(),
                amountToDetect = 0.0,
                isTransfer = false,
                tagIds = listOf(trip.id),
            )
        }

        assertThat(repository.getTagUsage().first().map { it.tag.name to it.transactionCount })
            .containsExactly("Office" to 0, "Trip" to 2).inOrder()

        repository.deleteTag("1")
        assertThat(repository.getTagUsage().first().map { it.tag.name }).containsExactly("Office")
        assertThat(database.transactionDao().findEntityById("a")).isNotNull()
    }
}
