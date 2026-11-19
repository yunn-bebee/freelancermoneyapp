package com.example.freelancermoneyapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.ui.add.AddTransactionActivity
import com.example.freelancermoneyapp.ui.main.MainViewModel
import com.example.freelancermoneyapp.ui.main.MainViewModelFactory
import com.example.freelancermoneyapp.ui.main.TransactionAdapter
import com.example.freelancermoneyapp.util.CurrencyFormatter
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var tvBalance: TextView
    private lateinit var rvTransactions: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var fabAdd: FloatingActionButton

    private lateinit var adapter: TransactionAdapter
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        initViewModel()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun initViews() {
        tvIncome = findViewById(R.id.tvIncome)
        tvExpense = findViewById(R.id.tvExpense)
        tvBalance = findViewById(R.id.tvBalance)
        rvTransactions = findViewById(R.id.rvTransactions)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        fabAdd = findViewById(R.id.fabAdd)
    }

    private fun initViewModel() {
        val app = application as FreelancerMoneyApp
        val factory = MainViewModelFactory(app.transactionRepository)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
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
        viewModel.transactions.observe(this) { list ->
            adapter.submitList(list)
            tvEmptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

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

    /** Opens the Add/Edit screen in edit mode by passing the transaction id. */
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