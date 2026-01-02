package com.mindvault.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mindvault.R
import com.mindvault.models.JournalEntry
import com.mindvault.models.Transaction
import com.mindvault.models.ChatMessage
import java.text.SimpleDateFormat
import java.util.*

// Transaction Adapter
class TransactionAdapter(private val onDelete: (Transaction) -> Unit) :
    ListAdapter<Transaction, TransactionAdapter.ViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onDelete)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)

        fun bind(transaction: Transaction, onDelete: (Transaction) -> Unit) {
            tvDescription.text = transaction.description
            tvAmount.text = String.format("₹%.2f", transaction.amount)
            tvCategory.text = "${transaction.categoryEmoji} ${transaction.category}"
            tvTimestamp.text = formatTimestamp(transaction.timestamp)

            itemView.setOnLongClickListener {
                onDelete(transaction)
                true
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}

class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
    override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) = oldItem == newItem
}