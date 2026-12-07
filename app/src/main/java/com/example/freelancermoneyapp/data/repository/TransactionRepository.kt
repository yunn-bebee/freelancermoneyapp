package com.example.freelancermoneyapp.data.repository

import androidx.lifecycle.LiveData
import com.example.freelancermoneyapp.data.local.dao.TransactionDao
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType

class TransactionRepository(private val transactionDao: TransactionDao) {


    fun getTransactionsBetween(start: Long, end: Long): LiveData<List<Transaction>> =
        transactionDao.getTransactionsBetween(start, end)

    fun getTransactionsBetweenAndType(
        start: Long,
        end: Long,
        type: TransactionType
    ): LiveData<List<Transaction>> =
        transactionDao.getTransactionsBetweenAndType(start, end, type.name)

    fun getTotalIncomeBetween(start: Long, end: Long): LiveData<Double?> =
        transactionDao.getTotalIncomeBetween(start, end)

    fun getTotalExpenseBetween(start: Long, end: Long): LiveData<Double?> =
        transactionDao.getTotalExpenseBetween(start, end)

    suspend fun insert(transaction: Transaction): Long = transactionDao.insert(transaction)
    suspend fun update(transaction: Transaction) = transactionDao.update(transaction)
    suspend fun delete(transaction: Transaction) = transactionDao.delete(transaction)
    suspend fun getById(id: Long): Transaction? = transactionDao.getTransactionById(id)
}