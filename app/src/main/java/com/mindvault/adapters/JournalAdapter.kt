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

// Journal Adapter
class JournalAdapter(private val onDelete: (JournalEntry) -> Unit) :
    ListAdapter<JournalEntry, JournalAdapter.ViewHolder>(JournalDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_journal, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onDelete)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        private val tvAnalysis: TextView = itemView.findViewById(R.id.tvAnalysis)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)

        fun bind(entry: JournalEntry, onDelete: (JournalEntry) -> Unit) {
            tvContent.text = entry.content
            tvAnalysis.text = entry.aiAnalysis
            tvTimestamp.text = formatTimestamp(entry.timestamp)

            itemView.setOnLongClickListener {
                onDelete(entry)
                true
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}

class JournalDiffCallback : DiffUtil.ItemCallback<JournalEntry>() {
    override fun areItemsTheSame(oldItem: JournalEntry, newItem: JournalEntry) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: JournalEntry, newItem: JournalEntry) = oldItem == newItem
}