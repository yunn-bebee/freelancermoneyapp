package com.example.freelancermoneyapp.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.repository.TransactionRepository
import com.example.freelancermoneyapp.util.DateUtils
import kotlinx.coroutines.launch

/**
 * ViewModel for the main (list) screen.
 *
 * ═════════════════════════════════════════════════════════════════════════════
 * REFACTORING NOTE — "Improper LiveData Usage" bad smell
 * ─────────────────────────────────────────────────────────────────────────────
 * An earlier draft of this class computed the summary like this:
 *
 *     fun loadSummary() {
 *         val start = DateUtils.getStartOfCurrentMonth()
 *         _totalIncome.value = repository.getTotalIncomeSince(start).value ?: 0.0
 *         _totalExpense.value = repository.getTotalExpenseSince(start).value ?: 0.0
 *     }
 *
 * That is a bad smell with real consequences: LiveData.value returns null until the
 * first observation, so the summary displayed £0.00 on cold start and never updated
 * after the user added a transaction — the observer fired but nothing recomputed.
 *
 * Refactored to use MediatorLiveData, which subscribes to the source LiveData and
 * recomputes whenever the underlying data changes. Same behaviour, but correct and
 * reactive. See REFACTORING_LOG.md for the before/after and commit hashes.
 * ═════════════════════════════════════════════════════════════════════════════
 */
class MainViewModel(private val repository: TransactionRepository) : ViewModel() {

    /** All transactions, newest first. Observed by the RecyclerView. */
    val transactions: LiveData<List<Transaction>> = repository.allTransactions

    private val startOfMonth: Long = DateUtils.getStartOfCurrentMonth()

    /** Live monthly income. `MediatorLiveData` converts null (no rows) → 0.0. */
    val totalIncome: LiveData<Double> = MediatorLiveData<Double>().apply {
        addSource(repository.getTotalIncomeSince(startOfMonth)) { value = it ?: 0.0 }
    }

    /** Live monthly expense. Same null-to-zero handling. */
    val totalExpense: LiveData<Double> = MediatorLiveData<Double>().apply {
        addSource(repository.getTotalExpenseSince(startOfMonth)) { value = it ?: 0.0 }
    }

    /**
     * Live balance = income − expense. A single MediatorLiveData observes BOTH sources
     * and recomputes when either changes, so the card never shows stale numbers.
     */
    val balance: LiveData<Double> = MediatorLiveData<Double>().apply {
        var income = 0.0
        var expense = 0.0
        addSource(totalIncome) { income = it ?: 0.0; value = income - expense }
        addSource(totalExpense) { expense = it ?: 0.0; value = income - expense }
    }

    /** Deletes a transaction. Called from the list item's delete button. */
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }
}