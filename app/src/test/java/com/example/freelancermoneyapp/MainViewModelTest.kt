package com.example.freelancermoneyapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.freelancermoneyapp.data.local.entity.FilterType
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.data.repository.TransactionRepository
import com.example.freelancermoneyapp.ui.main.MainViewModel
import com.example.freelancermoneyapp.util.DateUtils
import com.example.freelancermoneyapp.util.MonthYear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeDao: FakeTransactionDao
    private lateinit var viewModel: MainViewModel

    private val thisMonth = MonthYear.now()
    private val lastMonth = thisMonth.previous()
    private val thisMonthDate = DateUtils.getStartOfMonth(thisMonth) + DAY_MS * 5
    private val lastMonthDate = DateUtils.getStartOfMonth(lastMonth) + DAY_MS * 5

    @Before
    fun setUp() {
        fakeDao = FakeTransactionDao()
        fakeDao.seed(
            Transaction(
                id = 1,
                amount = 100.0,
                type = TransactionType.INCOME,
                category = "Client Payment",
                date = thisMonthDate,
                note = "this month income"
            ),
            Transaction(
                id = 2,
                amount = 40.0,
                type = TransactionType.EXPENSE,
                category = "Software Subscription",
                date = thisMonthDate,
                note = "this month expense"
            ),
            Transaction(
                id = 3,
                amount = 200.0,
                type = TransactionType.INCOME,
                category = "Client Payment",
                date = lastMonthDate,
                note = "last month income"
            )
        )
        viewModel = MainViewModel(TransactionRepository(fakeDao))
    }

    @Test
    fun `expenseByCategory counts only this month's expenses`() {
        val totals = viewModel.expenseByCategory.getOrAwaitValue()
        assertEquals(mapOf("Software Subscription" to 40.0), totals)
    }

    @Test
    fun `incomeByCategory adds up amounts in the same category`() {
        fakeDao.seed(
            *fakeDao.allItems().toTypedArray(),
            Transaction(
                id = 4,
                amount = 50.0,
                type = TransactionType.INCOME,
                category = "Client Payment",
                date = thisMonthDate,
                note = "second payment"
            )
        )
        val second = MainViewModel(TransactionRepository(fakeDao))
        assertEquals(mapOf("Client Payment" to 150.0), second.incomeByCategory.getOrAwaitValue())
    }

    @Test
    fun `default filter is the current month and ALL`() {
        val state = viewModel.filterState.getOrAwaitValue()
        assertEquals(thisMonth, state.monthYear)
        assertEquals(FilterType.ALL, state.type)
    }

    @Test
    fun `transactions for the current month exclude other months`() {
        val transactions = viewModel.transactions.getOrAwaitValue()
        assertEquals(2, transactions.size)
        assertTrue(transactions.all { it.note.startsWith("this month") })
    }

    @Test
    fun `income filter shows only income in the current month`() {
        viewModel.setFilterType(FilterType.INCOME)
        val transactions = viewModel.transactions.getOrAwaitValue()
        assertEquals(1, transactions.size)
        assertEquals(TransactionType.INCOME, transactions[0].type)
        assertEquals(100.0, transactions[0].amount, 0.0)
    }

    @Test
    fun `expense filter shows only expenses in the current month`() {
        viewModel.setFilterType(FilterType.EXPENSE)
        val transactions = viewModel.transactions.getOrAwaitValue()
        assertEquals(1, transactions.size)
        assertEquals(TransactionType.EXPENSE, transactions[0].type)
        assertEquals(40.0, transactions[0].amount, 0.0)
    }

    @Test
    fun `navigateMonth previous shows last month transactions`() {
        viewModel.navigateMonth(-1)
        val state = viewModel.filterState.getOrAwaitValue()
        assertEquals(lastMonth, state.monthYear)
        val transactions = viewModel.transactions.getOrAwaitValue()
        assertEquals(1, transactions.size)
        assertEquals("last month income", transactions[0].note)
    }

    @Test
    fun `navigateMonth ignores an unknown direction`() {
        viewModel.navigateMonth(0)
        assertEquals(thisMonth, viewModel.filterState.getOrAwaitValue().monthYear)
    }

    @Test
    fun `totals and balance use the whole month not the type filter`() {
        assertEquals(100.0, viewModel.totalIncome.getOrAwaitValue(), 0.0)
        assertEquals(40.0, viewModel.totalExpense.getOrAwaitValue(), 0.0)
        assertEquals(60.0, viewModel.balance.getLatestValue(), 0.0)

        viewModel.setFilterType(FilterType.EXPENSE)
        assertEquals(100.0, viewModel.totalIncome.getOrAwaitValue(), 0.0)
        assertEquals(40.0, viewModel.totalExpense.getOrAwaitValue(), 0.0)
        assertEquals(60.0, viewModel.balance.getLatestValue(), 0.0)
    }

    @Test
    fun `deleteTransaction removes the row from the list`() {
        val existing = viewModel.transactions.getOrAwaitValue()
        val expense = existing.first { it.type == TransactionType.EXPENSE }
        viewModel.deleteTransaction(expense)
        val remaining = viewModel.transactions.getOrAwaitValue()
        assertEquals(1, remaining.size)
        assertEquals(TransactionType.INCOME, remaining[0].type)
        assertEquals(100.0, viewModel.totalIncome.getOrAwaitValue(), 0.0)
        assertEquals(0.0, viewModel.totalExpense.getOrAwaitValue(), 0.0)
        assertEquals(100.0, viewModel.balance.getLatestValue(), 0.0)
    }

    companion object {
        private const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
