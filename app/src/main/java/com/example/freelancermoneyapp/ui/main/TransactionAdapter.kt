package com.example.freelancermoneyapp.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.freelancermoneyapp.R
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.util.CurrencyFormatter
import com.example.freelancermoneyapp.util.DateUtils

/**
 * RecyclerView adapter for the transaction list.
 *
 * Two callbacks are now supplied by the Activity:
 *   - onItemClick  → opens the edit screen
 *   - onDeleteClick → shows the delete confirmation
 */
class TransactionAdapter(
    private val onItemClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvNote: TextView = itemView.findViewById(R.id.tvNote)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(transaction: Transaction) {
            val context = itemView.context

            val signedAmount = when (transaction.type) {
                TransactionType.INCOME -> "+${CurrencyFormatter.format(transaction.amount)}"
                TransactionType.EXPENSE -> "−${CurrencyFormatter.format(transaction.amount)}"
            }
            tvAmount.text = signedAmount

            val colorRes = if (transaction.type == TransactionType.INCOME)
                R.color.income_green else R.color.expense_red
            tvAmount.setTextColor(ContextCompat.getColor(context, colorRes))

            tvCategory.text = transaction.category
            tvDate.text = DateUtils.formatDate(transaction.date)

            if (transaction.note.isBlank()) {
                tvNote.visibility = View.GONE
            } else {
                tvNote.visibility = View.VISIBLE
                tvNote.text = transaction.note
            }

            // Row click → edit mode. The Activity decides where to navigate.
            itemView.setOnClickListener { onItemClick(transaction) }

            // Delete button → confirmation. Separate callback so the row click and the
            // delete tap don't conflict.
            btnDelete.setOnClickListener { onDeleteClick(transaction) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem == newItem
    }
}