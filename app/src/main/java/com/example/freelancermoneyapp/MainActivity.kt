package com.example.freelancermoneyapp

import android.graphics.Color
import com.example.freelancermoneyapp.ui.main.PieChartView
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freelancermoneyapp.data.local.entity.FilterType
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.ui.add.AddTransactionActivity
import com.example.freelancermoneyapp.ui.main.MainViewModel
import com.example.freelancermoneyapp.ui.main.MainViewModelFactory
import com.example.freelancermoneyapp.ui.main.TransactionAdapter
import com.example.freelancermoneyapp.util.CurrencyFormatter
import com.example.freelancermoneyapp.util.DateUtils
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var tvBalance: TextView
    private lateinit var tvMonthLabel: TextView
    private lateinit var tvMonthSubtitle: TextView
    private lateinit var btnPrevMonth: ImageButton
    private lateinit var btnNextMonth: ImageButton
    private lateinit var rvTransactions: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var chipAll: Chip
    private lateinit var chipIncome: Chip
    private lateinit var chipExpense: Chip

    private lateinit var adapter: TransactionAdapter
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        initViewModel()
        setupMonthNavigator()
        setupFilterChips()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun initViews() {
        tvIncome = findViewById(R.id.tvIncome)
        tvExpense = findViewById(R.id.tvExpense)
        tvBalance = findViewById(R.id.tvBalance)
        tvMonthLabel = findViewById(R.id.tvMonthLabel)
        tvMonthSubtitle = findViewById(R.id.tvMonthSubtitle)
        btnPrevMonth = findViewById(R.id.btnPrevMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)
        rvTransactions = findViewById(R.id.rvTransactions)
        emptyState = findViewById(R.id.emptyState)
        fabAdd = findViewById(R.id.fabAdd)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)
        chipAll = findViewById(R.id.chipAll)
        chipIncome = findViewById(R.id.chipIncome)
        chipExpense = findViewById(R.id.chipExpense)
    }

    private fun initViewModel() {
        val app = application as FreelancerMoneyApp
        val factory = MainViewModelFactory(app.transactionRepository)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
    }

    private fun setupMonthNavigator() {
        btnPrevMonth.setOnClickListener { viewModel.navigateMonth(-1) }
        btnNextMonth.setOnClickListener { viewModel.navigateMonth(1) }
    }

    private fun setupFilterChips() {
        chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val id = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            when (id) {
                R.id.chipAll -> viewModel.setFilterType(FilterType.ALL)
                R.id.chipIncome -> viewModel.setFilterType(FilterType.INCOME)
                R.id.chipExpense -> viewModel.setFilterType(FilterType.EXPENSE)
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            onItemClick = { transaction -> openEditScreen(transaction) },
            onDeleteClick = { transaction -> confirmDelete(transaction) }
        )
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter
    }

    private fun setupFab() {
        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddTransactionActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.filterState.observe(this) { state ->
            tvMonthLabel.text = DateUtils.formatMonth(state.monthYear).uppercase()
            when (state.type) {
                FilterType.ALL -> chipAll.isChecked = true
                FilterType.INCOME -> chipIncome.isChecked = true
                FilterType.EXPENSE -> chipExpense.isChecked = true
            }
        }

        viewModel.transactions.observe(this) { list ->
            adapter.submitList(list)
            tvMonthSubtitle.text = resources.getQuantityString(
                R.plurals.transaction_count, list.size, list.size)
            if (list.isEmpty()) {
                emptyState.visibility = View.VISIBLE
                rvTransactions.visibility = View.GONE
            } else {
                emptyState.visibility = View.GONE
                rvTransactions.visibility = View.VISIBLE
            }
        }

        var byCategory = emptyMap<String, Double>()
        viewModel.expenseByCategory.observe(this) { byCategory = it }
        tvExpense.setOnClickListener { showExpenseChart(byCategory) }

        viewModel.totalIncome.observe(this) { amount ->
            tvIncome.text = CurrencyFormatter.format(amount)
        }
        viewModel.totalExpense.observe(this) { amount ->
            tvExpense.text = CurrencyFormatter.format(amount)
        }
        viewModel.balance.observe(this) { amount ->
            tvBalance.text = CurrencyFormatter.format(amount)
        }
    }

    private fun showExpenseChart(data: Map<String, Double>) {
        val dialog = AlertDialog.Builder(this).setTitle(R.string.statistics)
        if (data.isEmpty()) {
            dialog.setMessage(R.string.no_expenses).show()
            return
        }
        val colors = listOf(Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA,
            Color.CYAN, Color.YELLOW, Color.GRAY)
        val density = resources.displayMetrics.density
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        layout.addView(
            PieChartView(this, data.values.toList(), colors),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (200 * density).toInt())
        )
        data.entries.forEachIndexed { i, (category, amount) ->
            layout.addView(TextView(this).apply {
                text = "● $category: ${CurrencyFormatter.format(amount)}"
                setTextColor(colors[i % colors.size])
                setPadding((24 * density).toInt(), 8, 0, 8)
            })
        }
        dialog.setView(layout).show()
    }

    private fun openEditScreen(transaction: Transaction) {
        val intent = Intent(this, AddTransactionActivity::class.java)
        intent.putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID, transaction.id)
        startActivity(intent)
    }

    private fun confirmDelete(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirmation_title)
            .setMessage(R.string.delete_confirmation_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteTransaction(transaction)
            }
            .show()
    }
}