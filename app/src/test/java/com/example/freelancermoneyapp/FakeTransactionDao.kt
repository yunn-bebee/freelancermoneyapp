package com.example.freelancermoneyapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.freelancermoneyapp.data.local.dao.TransactionDao
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType

/**
 * In-memory [TransactionDao] for unit tests. Returned LiveData instances are
 * refreshed after every write so ViewModel observers see updates.
 */
class FakeTransactionDao : TransactionDao {

    private val items = mutableListOf<Transaction>()
    private var nextId = 1L
    var failWrites: Boolean = false

    private val queries = mutableListOf<MutableLiveData<*>>()
    private val computers = mutableListOf<() -> Any?>()

    private fun <T> trackedLiveData(compute: () -> T): LiveData<T> {
        val live = MutableLiveData(compute())
        queries.add(live)
        computers.add { compute() }
        return live
    }

    private fun refresh() {
        for (i in queries.indices) {
            @Suppress("UNCHECKED_CAST")
            (queries[i] as MutableLiveData<Any?>).value = computers[i]()
        }
    }

    fun seed(vararg transactions: Transaction) {
        items.clear()
        nextId = 1L
        transactions.forEach { stored ->
            val id = if (stored.id == 0L) nextId++ else stored.id
            if (id >= nextId) nextId = id + 1
            items.add(stored.copy(id = id))
        }
        refresh()
    }

    fun findById(id: Long): Transaction? = items.firstOrNull { it.id == id }

    fun allItems(): List<Transaction> = items.toList()

    override suspend fun insert(transaction: Transaction): Long {
        if (failWrites) throw IllegalStateException("insert failed")
        val id = if (transaction.id == 0L) nextId++ else transaction.id
        if (id >= nextId) nextId = id + 1
        items.removeAll { it.id == id }
        items.add(transaction.copy(id = id))
        refresh()
        return id
    }

    override suspend fun update(transaction: Transaction) {
        if (failWrites) throw IllegalStateException("update failed")
        val index = items.indexOfFirst { it.id == transaction.id }
        if (index >= 0) items[index] = transaction
        refresh()
    }

    override suspend fun delete(transaction: Transaction) {
        if (failWrites) throw IllegalStateException("delete failed")
        items.removeAll { it.id == transaction.id }
        refresh()
    }

    override fun getAllTransactions(): LiveData<List<Transaction>> =
        trackedLiveData { items.sortedByDescending { it.date } }

    override suspend fun getTransactionById(id: Long): Transaction? =
        items.firstOrNull { it.id == id }

    override fun getTotalIncomeSince(startDate: Long): LiveData<Double?> =
        trackedLiveData { sumOrNull(TransactionType.INCOME) { it.date >= startDate } }

    override fun getTotalExpenseSince(startDate: Long): LiveData<Double?> =
        trackedLiveData { sumOrNull(TransactionType.EXPENSE) { it.date >= startDate } }

    override fun getTransactionsBetween(start: Long, end: Long): LiveData<List<Transaction>> =
        trackedLiveData {
            items.filter { it.date in start..end }.sortedByDescending { it.date }
        }

    override fun getTransactionsBetweenAndType(
        start: Long,
        end: Long,
        type: String
    ): LiveData<List<Transaction>> =
        trackedLiveData {
            items.filter { it.date in start..end && it.type.name == type }
                .sortedByDescending { it.date }
        }

    override fun getTotalIncomeBetween(start: Long, end: Long): LiveData<Double?> =
        trackedLiveData {
            sumOrNull(TransactionType.INCOME) { it.date in start..end }
        }

    override fun getTotalExpenseBetween(start: Long, end: Long): LiveData<Double?> =
        trackedLiveData {
            sumOrNull(TransactionType.EXPENSE) { it.date in start..end }
        }

    private fun sumOrNull(type: TransactionType, predicate: (Transaction) -> Boolean): Double? {
        val matches = items.filter { it.type == type && predicate(it) }
        return if (matches.isEmpty()) null else matches.sumOf { it.amount }
    }
}
