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


// Chat Adapter
class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.ViewHolder>(ChatDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)

        fun bind(message: ChatMessage) {
            tvMessage.text = message.message
            tvTimestamp.text = formatTimestamp(message.timestamp)

            val layoutParams = tvMessage.layoutParams as ViewGroup.MarginLayoutParams
            if (message.isUser) {
                layoutParams.marginStart = 64
                layoutParams.marginEnd = 16
                tvMessage.setBackgroundResource(R.drawable.bg_message_user)
            } else {
                layoutParams.marginStart = 16
                layoutParams.marginEnd = 64
                tvMessage.setBackgroundResource(R.drawable.bg_message_ai)
            }
            tvMessage.layoutParams = layoutParams
        }

        private fun formatTimestamp(timestamp: Long): String {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}

class ChatDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
    override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem == newItem
}