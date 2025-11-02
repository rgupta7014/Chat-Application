package com.example.chatapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(
    private val chatList: ArrayList<ChatMessage>,
    private val currentUid: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val MSG_TYPE_SENT = 1
    private val MSG_TYPE_RECEIVED = 2

    override fun getItemViewType(position: Int): Int {
        val chat = chatList[position]
        return if (chat.senderId == currentUid) MSG_TYPE_SENT else MSG_TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == MSG_TYPE_SENT) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_message_sent, parent, false)
            SentViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_message_received, parent, false)
            ReceiverViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val chat = chatList[position]
        if (holder is SentViewHolder) {
            holder.bind(chat)
        } else if (holder is ReceiverViewHolder) {
            holder.bind(chat)
        }
    }

    override fun getItemCount(): Int = chatList.size

    // Format time only (hh:mm a → 10:45 PM)
    private fun formatTime(timestamp: Long?): String {
        if (timestamp == null) return ""
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    inner class SentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val sentMessage: TextView = itemView.findViewById(R.id.sentMessage)
        private val senderTime: TextView = itemView.findViewById(R.id.senderTime)

        fun bind(message: ChatMessage) {
            sentMessage.text = message.message
            senderTime.text = formatTime(message.timestamp)
        }
    }

    inner class ReceiverViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val receivedMessage: TextView = itemView.findViewById(R.id.receiveredMessage)
        private val receiverTime: TextView = itemView.findViewById(R.id.receiverTime)

        fun bind(message: ChatMessage) {
            receivedMessage.text = message.message
            receiverTime.text = formatTime(message.timestamp)
        }
    }
}
