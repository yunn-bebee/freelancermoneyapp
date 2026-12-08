package com.example.freelancermoneyapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freelancermoneyapp.data.local.entity.FilterType
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.ui.add.AddTransactionActivity
import com.example.freelancermoneyapp.ui.main.MainViewModel
import com.example.freelancermoneyapp.ui.main.MainViewModelFactory
import com.example.freelancermoneyapp.ui.main.PieChartView
import com.example.freelancermoneyapp.ui.main.TransactionAdapter
import com.example.freelancermoneyapp.util.CurrencyFormatter
import com.example.freelancermoneyapp.util.DateUtils
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.toColorInt

class MainActivity : AppCompatActivity() {

    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var tvBalance: TextView
    private lateinit var tvMonthLabel: TextView
    private lateinit var tvMonthSubtitle: TextView
    private lateinit var btnPrevMonth: ImageButton
    private lateinit var btnNextMonth: ImageButton
    private lateinit var btnCharts: ImageButton
    private lateinit var btnExport: ImageButton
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
        btnCharts = findViewById(R.id.btnCharts)
        btnExport = findViewById(R.id.btnExport)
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

        var expenseByCat = emptyMap<String, Double>()
        var incomeByCat = emptyMap<String, Double>()
        viewModel.expenseByCategory.observe(this) { expenseByCat = it }
        viewModel.incomeByCategory.observe(this) { incomeByCat = it }

        btnCharts.setOnClickListener { showCategoryCharts(incomeByCat, expenseByCat) }
        btnExport.setOnClickListener { exportCurrentMonthCsv() }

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

    private fun showCategoryCharts(income: Map<String, Double>, expense: Map<String, Double>) {
        val density = resources.displayMetrics.density
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        fun addSection(titleRes: Int, data: Map<String, Double>, emptyRes: Int) {
            layout.addView(TextView(this).apply {
                text = getString(titleRes)
                setPadding(0, (16 * density).toInt(), 0, 8)
                textSize = 16f
            })
            if (data.isEmpty()) {
                layout.addView(TextView(this).apply { text = getString(emptyRes) })
                return
            }
            val colors = listOf(
                "#4CAF50".toColorInt(), // green
                "#2196F3".toColorInt(), // blue
                "#FF9800".toColorInt(), // orange
                "#E91E63".toColorInt(), // pink
                "#9C27B0".toColorInt(), // purple
                "#00BCD4".toColorInt(), // cyan
                "#795548".toColorInt(), // brown
                "#607D8B".toColorInt()  // blue-grey
            )
            layout.addView(
                PieChartView(this, data.values.toList(), colors),
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (180 * density).toInt()
                )
            )
            data.entries.forEachIndexed { i, (category, amount) ->
                layout.addView(TextView(this).apply {
                    text = "● $category: ${CurrencyFormatter.format(amount)}"
                    setTextColor(colors[i % colors.size])
                    setPadding((16 * density).toInt(), 4, 0, 4)
                })
            }
        }

        addSection(R.string.income_by_category, income, R.string.no_income)
        addSection(R.string.expense_by_category, expense, R.string.no_expenses)

        AlertDialog.Builder(this)
            .setTitle(R.string.charts_title)
            .setView(layout)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun exportCurrentMonthCsv() {
        val transactions = viewModel.transactions.value ?: emptyList()
        if (transactions.isEmpty()) {
            Toast.makeText(this, R.string.export_failed, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val fileName = "transactions_${System.currentTimeMillis()}.csv"
            val file = File(cacheDir, fileName)
            FileWriter(file).use { writer ->
                writer.append("Date,Type,Category,Amount,Note\n")
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                transactions.forEach { t ->
                    val date = sdf.format(Date(t.date))
                    val note = t.note.replace("\"", "\"\"").replace("\n", " ")
                    writer.append("$date,${t.type},${t.category},${t.amount},\"$note\"\n")
                }
            }
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(share, getString(R.string.export_csv)))
            Toast.makeText(this, R.string.export_success, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, R.string.export_failed, Toast.LENGTH_SHORT).show()
        }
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