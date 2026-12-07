package com.example.freelancermoneyapp.ui.add

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import androidx.lifecycle.ViewModelProvider
import com.example.freelancermoneyapp.FreelancerMoneyApp
import com.example.freelancermoneyapp.R
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.util.CurrencyFormatter
import com.example.freelancermoneyapp.util.DateUtils
import java.util.Calendar

/**
 * Add / Edit Transaction screen.
 *
 * The screen is driven by one Intent extra: EXTRA_TRANSACTION_ID.
 *  - Absent  → add mode (empty form, "New Transaction" title)
 *  - Present → edit mode (form pre-filled, "Edit Transaction" title)
 */
class AddTransactionActivity : AppCompatActivity() {

    companion object {
        /** Intent extra key. Long value = editing existing; absent = adding new. */
        private const val STATE_DATE = "state_date"
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    }

    private lateinit var etAmount: EditText
    private lateinit var etNote: EditText
    private lateinit var spCategory: Spinner
    private lateinit var rbIncome: RadioButton
    private lateinit var rbExpense: RadioButton
    private lateinit var btnPickDate: Button
    private lateinit var btnSave: Button
    private lateinit var tvSelectedDate: TextView

    private lateinit var viewModel: AddTransactionViewModel

    private var selectedDate: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        setupToolbar()
        initViewModel()
        savedInstanceState?.let { selectedDate = it.getLong(STATE_DATE, selectedDate) }
        setupViews()
        observeViewModel()
        handleEditModeIfNeeded(savedInstanceState != null)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(STATE_DATE, selectedDate)
    }

    private fun initViewModel() {
        val app = application as FreelancerMoneyApp
        val factory = AddTransactionViewModelFactory(app.transactionRepository)
        viewModel = ViewModelProvider(this, factory)[AddTransactionViewModel::class.java]
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun setupViews() {
        etAmount = findViewById(R.id.etAmount)
        etNote = findViewById(R.id.etNote)
        spCategory = findViewById(R.id.spCategory)
        rbIncome = findViewById(R.id.rbIncome)
        rbExpense = findViewById(R.id.rbExpense)
        btnPickDate = findViewById(R.id.btnPickDate)
        btnSave = findViewById(R.id.btnSave)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)

        ArrayAdapter.createFromResource(
            this,
            R.array.transaction_categories,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spCategory.adapter = adapter
        }

        tvSelectedDate.text = DateUtils.formatDate(selectedDate)
        btnPickDate.setOnClickListener { showDatePicker() }
        btnSave.setOnClickListener { handleSaveClick() }
    }

    /**
     * Reads the incoming Intent. If it carries a transaction id, switches the ViewModel
     * into edit mode and asks it to load the existing data. Otherwise, leaves the form
     * at its defaults for a new transaction.
     */
    private fun handleEditModeIfNeeded(restored: Boolean) {
        val id = intent.getLongExtra(EXTRA_TRANSACTION_ID, -1L)
        if (id != -1L) {
            // Rename the action bar to reflect mode
            supportActionBar?.title = getString(R.string.edit_transaction_title)
            viewModel.loadForEdit(id, restored)
        } else {
            supportActionBar?.title = getString(R.string.add_transaction_title)
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 12)
                }
                selectedDate = picked.timeInMillis
                tvSelectedDate.text = DateUtils.formatDate(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun handleSaveClick() {
        val amountInput = etAmount.text?.toString().orEmpty()
        val category = spCategory.selectedItem?.toString().orEmpty()
        val note = etNote.text?.toString().orEmpty()
        val type = if (rbIncome.isChecked) TransactionType.INCOME else TransactionType.EXPENSE

        viewModel.saveTransaction(amountInput, type, category, selectedDate, note)
    }

    private fun observeViewModel() {
        // Pre-fill the form once the edit-mode transaction loads.
        viewModel.loadedTransaction.observe(this) { transaction ->
            transaction?.let {
                populateForm(it)
                viewModel.onFormPopulated()
            }
        }

        viewModel.saveResult.observe(this) { result ->
            when (result) {
                is AddTransactionViewModel.SaveResult.Success -> {
                    Toast.makeText(this, R.string.transaction_saved, Toast.LENGTH_SHORT).show()
                    finish()
                }
                is AddTransactionViewModel.SaveResult.Error -> {
                    val message = when (val error = result.error) {
                        is AddTransactionViewModel.SaveError.InvalidAmount ->
                            getString(R.string.error_invalid_amount)
                        is AddTransactionViewModel.SaveError.MissingCategory ->
                            getString(R.string.error_missing_category)
                        is AddTransactionViewModel.SaveError.SaveFailed -> {
                            val cause = error.causeMessage
                            if (cause.isNullOrBlank()) {
                                getString(R.string.error_could_not_save)
                            } else {
                                getString(R.string.error_could_not_save_with_reason, cause)
                            }
                        }
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /** Maps a loaded Transaction onto the form widgets. */
    private fun populateForm(transaction: Transaction) {
        etAmount.setText(CurrencyFormatter.formatPlain(transaction.amount))
        etNote.setText(transaction.note)
        selectedDate = transaction.date
        tvSelectedDate.text = DateUtils.formatDate(transaction.date)

        if (transaction.type == TransactionType.INCOME) rbIncome.isChecked = true
        else rbExpense.isChecked = true

        // Match the category to the Spinner's items
        @Suppress("UNCHECKED_CAST")
        val adapter = spCategory.adapter as ArrayAdapter<String>
        val index = (0 until adapter.count).firstOrNull {
            adapter.getItem(it) == transaction.category
        } ?: (adapter.count - 1) // fall back to last item ("Other")
        spCategory.setSelection(index)
    }
}