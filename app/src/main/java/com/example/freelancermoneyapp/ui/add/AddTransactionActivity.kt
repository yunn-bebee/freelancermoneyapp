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
import androidx.lifecycle.ViewModelProvider
import com.example.freelancermoneyapp.FreelancerMoneyApp
import com.example.freelancermoneyapp.R
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.util.DateUtils
import java.util.Calendar

/**
 * The View layer of the Add Transaction screen.
 *
 * DESIGN NOTE (MVVM): This class does three things and nothing else —
 *   1. Wires widgets to the layout (setupViews)
 *   2. Forwards user input to the ViewModel (handleSaveClick)
 *   3. Renders the ViewModel's result (observeViewModel)
 *
 * It contains no validation logic, no database access, and no business rules. That is
 * the entire point of MVVM: the Activity is disposable and replaceable; the ViewModel
 * holds the intelligence.
 */
class AddTransactionActivity : AppCompatActivity() {

    // --- View references ---
    private lateinit var etAmount: EditText
    private lateinit var etNote: EditText
    private lateinit var spCategory: Spinner
    private lateinit var rbIncome: RadioButton
    private lateinit var rbExpense: RadioButton
    private lateinit var btnPickDate: Button
    private lateinit var btnSave: Button
    private lateinit var tvSelectedDate: TextView

    private lateinit var viewModel: AddTransactionViewModel

    /** The date currently selected in the form. Defaults to today. */
    private var selectedDate: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        initViewModel()
        setupViews()
        observeViewModel()
    }

    /**
     * Builds the ViewModel with its repository dependency.
     * The repository comes from the Application class (composition root).
     */
    private fun initViewModel() {
        val app = application as FreelancerMoneyApp
        val factory = AddTransactionViewModelFactory(app.transactionRepository)
        viewModel = ViewModelProvider(this, factory)[AddTransactionViewModel::class.java]
    }

    /** Finds views, populates the category spinner, and attaches listeners. */
    private fun setupViews() {
        etAmount = findViewById(R.id.etAmount)
        etNote = findViewById(R.id.etNote)
        spCategory = findViewById(R.id.spCategory)
        rbIncome = findViewById(R.id.rbIncome)
        rbExpense = findViewById(R.id.rbExpense)
        btnPickDate = findViewById(R.id.btnPickDate)
        btnSave = findViewById(R.id.btnSave)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)

        // Populate categories from a string-array resource.
        // Using an ArrayAdapter keeps the Spinner declarative and avoids manual index logic.
        ArrayAdapter.createFromResource(
            this,
            R.array.transaction_categories,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spCategory.adapter = adapter
        }

        // Show today's date immediately so the user always knows what will be saved.
        tvSelectedDate.text = DateUtils.formatDate(selectedDate)

        btnPickDate.setOnClickListener { showDatePicker() }
        btnSave.setOnClickListener { handleSaveClick() }
    }

    /** Displays a native date picker and updates the selected date on confirmation. */
    private fun showDatePicker() {
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 12) // noon avoids timezone edge cases
                }
                selectedDate = picked.timeInMillis
                tvSelectedDate.text = DateUtils.formatDate(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /** Reads widget values and hands them to the ViewModel. */
    private fun handleSaveClick() {
        val amountInput = etAmount.text?.toString().orEmpty()
        val category = spCategory.selectedItem?.toString().orEmpty()
        val note = etNote.text?.toString().orEmpty()
        val type = if (rbIncome.isChecked) TransactionType.INCOME else TransactionType.EXPENSE

        viewModel.saveTransaction(amountInput, type, category, selectedDate, note)
    }

    /**
     * Observes the ViewModel's save result and reacts.
     * Because LiveData is lifecycle-aware, this observer is automatically removed when
     * the Activity is destroyed — no memory leaks, no manual cleanup.
     */
    private fun observeViewModel() {
        viewModel.saveResult.observe(this) { result ->
            when (result) {
                is AddTransactionViewModel.SaveResult.Success -> {
                    Toast.makeText(this, R.string.transaction_saved, Toast.LENGTH_SHORT).show()
                    finish() // return to the list screen
                }
                is AddTransactionViewModel.SaveResult.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}