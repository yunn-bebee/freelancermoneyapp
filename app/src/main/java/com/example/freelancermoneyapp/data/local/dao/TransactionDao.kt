package com.example.freelancermoneyapp.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.freelancermoneyapp.data.local.entity.Transaction

@Dao
interface TransactionDao {

    // ---------- WRITE ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction): Long

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    // ---------- READ (legacy — kept for compatibility) ----------
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): Transaction?

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'INCOME' AND date >= :startDate")
    fun getTotalIncomeSince(startDate: Long): LiveData<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'EXPENSE' AND date >= :startDate")
    fun getTotalExpenseSince(startDate: Long): LiveData<Double?>

    // ---------- READ (range-based — used by MainViewModel) ----------
    @Query("SELECT * FROM transactions WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    fun getTransactionsBetween(start: Long, end: Long): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE date BETWEEN :start AND :end AND type = :type ORDER BY date DESC")
    fun getTransactionsBetweenAndType(
        start: Long,
        end: Long,
        type: String
    ): LiveData<List<Transaction>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'INCOME' AND date BETWEEN :start AND :end")
    fun getTotalIncomeBetween(start: Long, end: Long): LiveData<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'EXPENSE' AND date BETWEEN :start AND :end")
    fun getTotalExpenseBetween(start: Long, end: Long): LiveData<Double?>
}