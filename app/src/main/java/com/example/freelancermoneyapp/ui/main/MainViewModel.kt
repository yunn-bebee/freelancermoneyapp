package com.example.freelancermoneyapp.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.freelancermoneyapp.data.local.entity.FilterType
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.data.repository.TransactionRepository
import com.example.freelancermoneyapp.util.DateUtils
import com.example.freelancermoneyapp.util.MonthYear
import kotlinx.coroutines.launch

class MainViewModel(private val repository: TransactionRepository) : ViewModel() {

    data class FilterState(val monthYear: MonthYear, val type: FilterType)

    private val _filterState = MutableLiveData(FilterState(MonthYear.now(), FilterType.ALL))
    val filterState: LiveData<FilterState> = _filterState

    val transactions: LiveData<List<Transaction>> = _filterState.switchMap { state ->
        val start = DateUtils.getStartOfMonth(state.monthYear)
        val end = DateUtils.getEndOfMonth(state.monthYear)
        when (state.type) {
            FilterType.ALL -> repository.getTransactionsBetween(start, end)
            FilterType.INCOME ->
                repository.getTransactionsBetweenAndType(start, end, TransactionType.INCOME)
            FilterType.EXPENSE ->
                repository.getTransactionsBetweenAndType(start, end, TransactionType.EXPENSE)
        }
    }

    val totalIncome: LiveData<Double> = _filterState.switchMap { state ->
        val start = DateUtils.getStartOfMonth(state.monthYear)
        val end = DateUtils.getEndOfMonth(state.monthYear)
        repository.getTotalIncomeBetween(start, end).map { it ?: 0.0 }
    }

    val totalExpense: LiveData<Double> = _filterState.switchMap { state ->
        val start = DateUtils.getStartOfMonth(state.monthYear)
        val end = DateUtils.getEndOfMonth(state.monthYear)
        repository.getTotalExpenseBetween(start, end).map { it ?: 0.0 }
    }

    val balance: LiveData<Double> = MediatorLiveData<Double>().apply {
        var income = 0.0
        var expense = 0.0
        addSource(totalIncome) { income = it; value = income - expense }
        addSource(totalExpense) { expense = it; value = income - expense }
    }

    /** Expense totals per category for the selected month. */
    val expenseByCategory: LiveData<Map<String, Double>> = _filterState.switchMap { state ->
        repository.getTransactionsBetween(
            DateUtils.getStartOfMonth(state.monthYear),
            DateUtils.getEndOfMonth(state.monthYear)
        ).map { list ->
            list.filter { it.type == TransactionType.EXPENSE }
                .groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
        }
    }

    /** Income totals per category for the selected month. */
    val incomeByCategory: LiveData<Map<String, Double>> = _filterState.switchMap { state ->
        repository.getTransactionsBetween(
            DateUtils.getStartOfMonth(state.monthYear),
            DateUtils.getEndOfMonth(state.monthYear)
        ).map { list ->
            list.filter { it.type == TransactionType.INCOME }
                .groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
        }
    }

    fun navigateMonth(direction: Int) {
        val current = _filterState.value ?: return
        val newMonth = when (direction) {
            -1 -> current.monthYear.previous()
            1 -> current.monthYear.next()
            else -> return
        }
        _filterState.value = current.copy(monthYear = newMonth)
    }

    fun setFilterType(type: FilterType) {
        val current = _filterState.value ?: return
        _filterState.value = current.copy(type = type)
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch { repository.delete(transaction) }
    }
}