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
 * DESIGN NOTE — uses ListAdapter + DiffUtil, NOT RecyclerView.Adapter + notifyDataSetChanged().
 * `notifyDataSetChanged()` is a well-known "Performance Leak" / bad smell: it redraws the
 * entire list on every change, loses animations, and cannot tell the RecyclerView which
 * specific item moved. DiffUtil computes the minimal set of changes on a background
 * thread and animates them precisely. This is also why we can pass the whole list to
 * `submitList()` and forget about it.
 *
 * DESIGN NOTE — callbacks as constructor parameters. The adapter does not know about the
 * Activity or ViewModel. That keeps it pure and unit-testable, and satisfies the
 * "tell, don't ask" principle: the list says "someone deleted this" and lets the caller
 * decide what to do.
 */
class TransactionAdapter(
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

    /** One row in the list. Holds direct references to its widgets. */
    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvNote: TextView = itemView.findViewById(R.id.tvNote)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(transaction: Transaction) {
            val context = itemView.context

            // Income displays with a "+" prefix and green tint; expense with "−" and red.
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

            // Hide the note row entirely when empty — no awkward blank line.
            if (transaction.note.isBlank()) {
                tvNote.visibility = View.GONE
            } else {
                tvNote.visibility = View.VISIBLE
                tvNote.text = transaction.note
            }

            btnDelete.setOnClickListener { onDeleteClick(transaction) }
        }
    }

    /**
     * DiffUtil callback — tells RecyclerView how to tell two Transactions apart.
     * `areItemsTheSame` compares identity (id), `areContentsTheSame` compares content
     * (data class equals) so unchanged rows are not re-bound.
     */
    companion object DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem == newItem
    }
}