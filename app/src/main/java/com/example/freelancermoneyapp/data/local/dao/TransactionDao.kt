package com.example.freelancermoneyapp.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.freelancermoneyapp.data.local.entity.Transaction

/**
 * Data Access Object for the "transactions" table.
 *
 * DESIGN NOTE: The DAO is an interface. Room generates the implementation at compile
 * time (via KSP), which means any SQL syntax error is caught during the BUILD, not at
 * runtime. This is why our CI pipeline is valuable — it runs the KSP compiler on every
 * push, so a broken query fails the build immediately.
 *
 * READ methods return LiveData so the UI observes the database reactively (Observer
 * pattern under the hood). WRITE methods are `suspend` because Room forbids database
 * work on the main thread.
 */
@Dao
interface TransactionDao {

    // ---------- WRITE OPERATIONS ----------

    /** Inserts a new transaction. Returns the generated primary key. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction): Long

    /** Updates an existing transaction (matched by id). */
    @Update
    suspend fun update(transaction: Transaction)

    /** Deletes a transaction. */
    @Delete
    suspend fun delete(transaction: Transaction)

    // ---------- READ OPERATIONS ----------

    /** All transactions, newest first. LiveData auto-refreshes when the table changes. */
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): LiveData<List<Transaction>>

    /** Loads a single transaction for the edit screen. */
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): Transaction?

    /**
     * Total income since a given date.
     * Note the return type is `Double?` — SQL SUM() returns NULL when there are no rows,
     * so a non-nullable type here would cause a crash on a fresh install.
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'INCOME' AND date >= :startDate")
    fun getTotalIncomeSince(startDate: Long): LiveData<Double?>

    /** Total expenses since a given date. Same null-handling reasoning as above. */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'EXPENSE' AND date >= :startDate")
    fun getTotalExpenseSince(startDate: Long): LiveData<Double?>
}