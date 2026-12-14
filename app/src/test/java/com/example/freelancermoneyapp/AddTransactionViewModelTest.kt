package com.example.freelancermoneyapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.data.repository.TransactionRepository
import com.example.freelancermoneyapp.ui.add.AddTransactionViewModel
import com.example.freelancermoneyapp.ui.add.AddTransactionViewModel.SaveError
import com.example.freelancermoneyapp.ui.add.AddTransactionViewModel.SaveResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AddTransactionViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeDao: FakeTransactionDao
    private lateinit var viewModel: AddTransactionViewModel

    private val date = 1_730_000_000_000L

    @Before
    fun setUp() {
        fakeDao = FakeTransactionDao()
        viewModel = AddTransactionViewModel(TransactionRepository(fakeDao))
    }

    @Test
    fun `starts in add mode`() {
        assertFalse(viewModel.isEditMode)
    }

    @Test
    fun `invalid amount posts InvalidAmount and does not insert`() {
        viewModel.saveTransaction("abc", TransactionType.INCOME, "Client Payment", date, "")
        val result = viewModel.saveResult.getOrAwaitValue()
        assertTrue(result is SaveResult.Error)
        assertEquals(SaveError.InvalidAmount, (result as SaveResult.Error).error)
        assertTrue(fakeDao.allItems().isEmpty())
    }

    @Test
    fun `blank category posts MissingCategory and does not insert`() {
        viewModel.saveTransaction("50000", TransactionType.INCOME, "  ", date, "")
        val result = viewModel.saveResult.getOrAwaitValue()
        assertTrue(result is SaveResult.Error)
        assertEquals(SaveError.MissingCategory, (result as SaveResult.Error).error)
        assertTrue(fakeDao.allItems().isEmpty())
    }

    @Test
    fun `valid save in add mode inserts and posts Success`() {
        viewModel.saveTransaction(
            "125500",
            TransactionType.INCOME,
            " Client Payment ",
            date,
            " first job "
        )
        val result = viewModel.saveResult.getOrAwaitValue()
        assertEquals(SaveResult.Success, result)
        assertEquals(1, fakeDao.allItems().size)
        val stored = fakeDao.allItems().single()
        assertEquals(125500.0, stored.amount, 0.0)
        assertEquals(TransactionType.INCOME, stored.type)
        assertEquals("Client Payment", stored.category)
        assertEquals(date, stored.date)
        assertEquals("first job", stored.note)
        assertTrue(stored.id > 0)
        assertFalse(viewModel.isEditMode)
    }

    @Test
    fun `loadForEdit populates the form source and switches to edit mode`() {
        fakeDao.seed(
            Transaction(
                id = 7,
                amount = 80.0,
                type = TransactionType.EXPENSE,
                category = "Travel",
                date = date,
                note = "train"
            )
        )
        viewModel.loadForEdit(7)
        assertTrue(viewModel.isEditMode)
        val loaded = viewModel.loadedTransaction.getOrAwaitValue()
        assertEquals(7L, loaded?.id)
        assertEquals(80.0, loaded?.amount)
        assertEquals("Travel", loaded?.category)
    }

    @Test
    fun `save in edit mode updates the existing row`() {
        fakeDao.seed(
            Transaction(
                id = 7,
                amount = 80.0,
                type = TransactionType.EXPENSE,
                category = "Travel",
                date = date,
                note = "train"
            )
        )
        viewModel.loadForEdit(7)
        viewModel.saveTransaction(
            "90000",
            TransactionType.EXPENSE,
            "Travel",
            date,
            "taxi"
        )
        val result = viewModel.saveResult.getOrAwaitValue()
        assertEquals(SaveResult.Success, result)
        assertEquals(1, fakeDao.allItems().size)
        val stored = fakeDao.findById(7)!!
        assertEquals(90000.0, stored.amount, 0.0)
        assertEquals("taxi", stored.note)
    }

    @Test
    fun `repository failure posts SaveFailed`() {
        fakeDao.failWrites = true
        viewModel.saveTransaction("10000", TransactionType.INCOME, "Other", date, "")
        val result = viewModel.saveResult.getOrAwaitValue()
        assertTrue(result is SaveResult.Error)
        val error = (result as SaveResult.Error).error
        assertTrue(error is SaveError.SaveFailed)
        assertEquals("insert failed", (error as SaveError.SaveFailed).causeMessage)
        assertTrue(fakeDao.allItems().isEmpty())
    }
}
