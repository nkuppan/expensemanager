package com.naveenapps.expensemanager.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.naveenapps.expensemanager.core.database.entity.AccountEntity
import com.naveenapps.expensemanager.core.database.entity.ExchangeRateSnapshotEntity
import com.naveenapps.expensemanager.core.database.entity.FrequentTransactionRow
import com.naveenapps.expensemanager.core.database.entity.TransactionAttachmentEntity
import com.naveenapps.expensemanager.core.database.entity.TransactionEntity
import com.naveenapps.expensemanager.core.database.entity.TransactionRelation
import com.naveenapps.expensemanager.core.model.TransactionType
import com.naveenapps.expensemanager.core.model.isTransfer
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao : BaseDao<TransactionEntity> {

    // The only lookup by id. Suspending, so it's safe inside the suspending @Transaction write
    // methods below, and allowed in common code once Room runs on Kotlin Multiplatform (DAO
    // functions there must be suspend or return Flow). The blocking findById() was removed.
    @Query("SELECT * from `transaction` WHERE id=:id")
    suspend fun findEntityById(id: String): TransactionEntity?

    // @Transaction is required here (not just on writes) because TransactionRelation embeds
    // multiple @Relation fields (category, fromAccount, toAccount, attachments). Room fetches
    // each relation via a separate sub-query and stitches the results back onto the parent rows
    // using a key->list map; without @Transaction that stitching isn't atomic with the main
    // query, so a concurrent write (e.g. attachments being deleted/reinserted on save) between
    // the main query and a relation sub-query can leave a row's key missing from the map and
    // throw NoSuchElementException from the generated getValue(...) call.
    @Transaction
    @Query("SELECT * FROM `transaction`")
    fun getAllTransaction(): Flow<List<TransactionRelation>>

    @Transaction
    @Query(
        """
        SELECT * FROM `transaction`
        WHERE `transaction`.from_account_id IN(:accounts)
        AND `transaction`.category_id IN(:categories)
        AND `transaction`.type IN(:transactionTypes)
        ORDER BY `transaction`.created_on DESC
        """,
    )
    fun getAllFilteredTransaction(
        accounts: List<String>,
        categories: List<String>,
        transactionTypes: List<Int>,
    ): Flow<List<TransactionRelation>>

    @Transaction
    @Query(
        """
        SELECT * FROM `transaction`
        WHERE `transaction`.from_account_id IN(:accounts)
        AND `transaction`.category_id IN(:categories)
        AND `transaction`.type IN(:transactionTypes)
        AND `transaction`.created_on BETWEEN :fromDate AND :toDate
        ORDER BY `transaction`.created_on DESC
        """,
    )
    fun getFilteredTransaction(
        accounts: List<String>,
        categories: List<String>,
        transactionTypes: List<Int>,
        fromDate: Long,
        toDate: Long,
    ): Flow<List<TransactionRelation>>

    // Entries logged more than once with the same type, category, account, amount and notes,
    // most used first (ties: most recently used). Notes are trimmed so "Tea" and "Tea " match.
    // Uses the created_on index; grouping runs over the window only, so it stays cheap.
    @Query(
        """
        SELECT type, category_id, from_account_id, amount, TRIM(notes) AS notes, COUNT(*) AS use_count
        FROM `transaction`
        WHERE `transaction`.type IN(:transactionTypes)
        AND `transaction`.created_on >= :since
        GROUP BY type, category_id, from_account_id, amount, TRIM(notes)
        HAVING COUNT(*) >= :minCount
        ORDER BY use_count DESC, MAX(created_on) DESC
        LIMIT :limit
        """,
    )
    fun getFrequentTransactions(
        transactionTypes: List<Int>,
        since: Long,
        minCount: Int,
        limit: Int,
    ): Flow<List<FrequentTransactionRow>>

    // Categories used for this type with matching notes (trimmed, case-insensitive), most used
    // first, ties by most recent. Suggests categories for a receipt from the payee's name.
    @Query(
        """
        SELECT category_id FROM `transaction`
        WHERE type = :transactionType AND LOWER(TRIM(notes)) = :notes
        GROUP BY category_id
        ORDER BY COUNT(*) DESC, MAX(created_on) DESC
        LIMIT :limit
        """,
    )
    suspend fun findCategoryIdsByNotes(transactionType: Int, notes: String, limit: Int): List<String>

    // Account of the latest entry of this type with matching notes.
    @Query(
        """
        SELECT from_account_id FROM `transaction`
        WHERE type = :transactionType AND LOWER(TRIM(notes)) = :notes
        ORDER BY created_on DESC
        LIMIT 1
        """,
    )
    suspend fun findLatestAccountIdByNotes(transactionType: Int, notes: String): String?

    @Update
    suspend fun updateAccount(accountEntity: AccountEntity)

    @Query("SELECT * FROM account WHERE id = :id")
    suspend fun findAccountById(id: String): AccountEntity?

    @Query(
        "SELECT * FROM transaction_attachment WHERE transaction_id = :transactionId ORDER BY created_on ASC",
    )
    suspend fun getTransactionAttachments(transactionId: String): List<TransactionAttachmentEntity>

    @Query("DELETE FROM transaction_attachment WHERE transaction_id = :transactionId")
    suspend fun removeTransactionAttachments(transactionId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactionAttachment(attachmentEntity: TransactionAttachmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRateSnapshot(snapshot: ExchangeRateSnapshotEntity)

    @Query("SELECT * FROM exchange_rate_snapshot WHERE id = :id")
    suspend fun findRateSnapshot(id: String): ExchangeRateSnapshotEntity?

    @Query("SELECT rate FROM exchange_rate_snapshot WHERE id = :id")
    suspend fun findRateSnapshotRate(id: String): Double?

    /** Drops snapshots no transaction links to any more (its rate was replaced, or it was deleted). */
    @Query(
        "DELETE FROM exchange_rate_snapshot WHERE id NOT IN " +
            "(SELECT rate_snapshot_id FROM `transaction` WHERE rate_snapshot_id IS NOT NULL)",
    )
    suspend fun deleteUnreferencedRateSnapshots()

    /**
     * Multiplier applied to [TransactionEntity.amount] when crediting the to-account:
     * the linked snapshot's rate for a cross-currency transfer, otherwise 1.0.
     */
    suspend fun toAccountRate(transactionEntity: TransactionEntity): Double {
        val snapshotId = transactionEntity.rateSnapshotId ?: return 1.0
        return checkNotNull(findRateSnapshotRate(snapshotId)) {
            "Transaction ${transactionEntity.id} links a missing rate snapshot $snapshotId"
        }
    }

    @Transaction
    suspend fun insertTransaction(
        transactionEntity: TransactionEntity,
        amountToDetect: Double,
        isTransfer: Boolean,
        attachmentPaths: List<String> = emptyList(),
        rateSnapshot: ExchangeRateSnapshotEntity? = null,
    ): Long {
        rateSnapshot?.let { insertRateSnapshot(it) }
        val id = insert(transactionEntity)
        if (id != -1L) {
            attachmentPaths.forEach { path ->
                insertTransactionAttachment(
                    TransactionAttachmentEntity(
                        id = Uuid.random().toString(),
                        transactionId = transactionEntity.id,
                        imagePath = path,
                        createdOn = Clock.System.now(),
                    ),
                )
            }
            val accountEntity = findAccountById(transactionEntity.fromAccountId)
            if (accountEntity != null) {
                updateAccount(
                    accountEntity.copy(
                        amount = accountEntity.amount + amountToDetect,
                    ),
                )
            }
            if (isTransfer && transactionEntity.toAccountId?.isNotBlank() == true) {
                val toAccountEntity = findAccountById(
                    transactionEntity.toAccountId!!,
                )
                if (toAccountEntity != null) {
                    updateAccount(
                        toAccountEntity.copy(
                            amount = toAccountEntity.amount +
                                (amountToDetect * -1 * toAccountRate(transactionEntity)),
                        ),
                    )
                }
            }
        }
        return id
    }

    /**
     * Reverses the balance effect of the transaction as it is currently stored. Must only be
     * called from inside a @Transaction method (see [updateTransaction] and
     * [deleteTransaction]) so the reversal and the write that follows are atomic; otherwise a
     * crash between the two leaves account balances permanently off.
     */
    suspend fun removePreviousEnteredAmount(transactionEntity: TransactionEntity) {
        val previousTransaction = findEntityById(transactionEntity.id)

        if (previousTransaction != null) {
            val previousAmountToDetect = if (previousTransaction.type == TransactionType.INCOME) {
                previousTransaction.amount * -1
            } else {
                previousTransaction.amount
            }
            val previousSelectedFromAccount = findAccountById(previousTransaction.fromAccountId)
            if (previousSelectedFromAccount != null) {
                updateAccount(
                    previousSelectedFromAccount.copy(
                        amount = previousSelectedFromAccount.amount + previousAmountToDetect,
                    ),
                )
            }

            if (previousTransaction.type.isTransfer() && previousTransaction.toAccountId?.isNotBlank() == true) {
                val toAccountEntity = findAccountById(
                    previousTransaction.toAccountId!!,
                )
                if (toAccountEntity != null) {
                    updateAccount(
                        toAccountEntity.copy(
                            amount = toAccountEntity.amount +
                                (previousAmountToDetect * -1 * toAccountRate(previousTransaction)),
                        ),
                    )
                }
            }
        }
    }

    /**
     * Atomically deletes a transaction and reverses its effect on the account balance(s).
     * Returns the number of deleted rows.
     */
    @Transaction
    suspend fun deleteTransaction(transactionEntity: TransactionEntity): Int {
        removePreviousEnteredAmount(transactionEntity)
        return delete(transactionEntity)
    }

    /**
     * Atomically updates a transaction: reverses the previously stored amount from the old
     * account(s), writes the new row and attachments, then applies the new amount.
     */
    @Transaction
    suspend fun updateTransaction(
        transactionEntity: TransactionEntity,
        amountToDetect: Double,
        isTransfer: Boolean,
        attachmentPaths: List<String> = emptyList(),
        rateSnapshot: ExchangeRateSnapshotEntity? = null,
    ) {
        removePreviousEnteredAmount(transactionEntity)
        rateSnapshot?.let { insertRateSnapshot(it) }
        update(transactionEntity)

        removeTransactionAttachments(transactionEntity.id)
        attachmentPaths.forEach { path ->
            insertTransactionAttachment(
                TransactionAttachmentEntity(
                    id = Uuid.random().toString(),
                    transactionId = transactionEntity.id,
                    imagePath = path,
                    createdOn = Clock.System.now(),
                ),
            )
        }

        val accountEntity = findAccountById(transactionEntity.fromAccountId)
        if (accountEntity != null) {
            updateAccount(
                accountEntity.copy(
                    amount = accountEntity.amount + amountToDetect,
                ),
            )
        }
        if (isTransfer && transactionEntity.toAccountId?.isNotBlank() == true) {
            val toAccountEntity = findAccountById(
                transactionEntity.toAccountId!!,
            )
            if (toAccountEntity != null) {
                updateAccount(
                    toAccountEntity.copy(
                        amount = toAccountEntity.amount +
                            (amountToDetect * -1 * toAccountRate(transactionEntity)),
                    ),
                )
            }
        }
    }
}
