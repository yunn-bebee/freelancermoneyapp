package com.example.freelancermoneyapp.data.repository

import androidx.lifecycle.LiveData
import com.example.freelancermoneyapp.data.local.dao.TransactionDao
import com.example.freelancermoneyapp.data.local.entity.Transaction

/**
 * Single source of truth for transaction data.
 *
 * DESIGN NOTE: The Repository sits between the ViewModel and the DAO. Today it simply
 * delegates, but it earns its place because:
 *   1. If you later add cloud sync, the ViewModel does not change at all — only this
 *      class gains a second data source.
 *   2. It gives the ViewModel a clean, testable API that can be faked in unit tests
 *      without touching Room or Android.
 *   3. It prevents the "Feature Envy" bad smell, where a ViewModel reaches directly
 *      into DAO internals.
 */
class TransactionRepository(private val transactionDao: TransactionDao) {

    /** Observable list of all transactions for the list screen. */
    val allTransactions: LiveData<List<Transaction>> = transactionDao.getAllTransactions()

    /** Observable monthly income total. */
    fun getTotalIncomeSince(startDate: Long): LiveData<Double?> =
        transactionDao.getTotalIncomeSince(startDate)

    /** Observable monthly expense total. */
    fun getTotalExpenseSince(startDate: Long): LiveData<Double?> =
        transactionDao.getTotalExpenseSince(startDate)

    /** Inserts a transaction and returns its new id. */
    suspend fun insert(transaction: Transaction): Long = transactionDao.insert(transaction)

    /** Updates an existing transaction. */
    suspend fun update(transaction: Transaction) = transactionDao.update(transaction)

    /** Deletes a transaction. */
    suspend fun delete(transaction: Transaction) = transactionDao.delete(transaction)

    /** Loads a single transaction for editing. */
    suspend fun getById(id: Long): Transaction? = transactionDao.getTransactionById(id)
}