package com.devpro.sportzone.feature.customer.messages.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.devpro.sportzone.core.domain.model.ChatMessage
import com.devpro.sportzone.databinding.ItemMessageReceivedBinding
import com.devpro.sportzone.databinding.ItemMessageSentBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessageAdapter(private val currentUserId: String?) : ListAdapter<ChatMessage, MessageAdapter.ViewHolder>(MessageDiffCallback()) {

    companion object {
        private const val TYPE_SENT = 1
        private const val TYPE_RECEIVED = 2
    }

    override fun getItemViewType(position: Int): Int {
        val message = getItem(position)
        // logic chuẩn: Nếu senderId của tin nhắn khớp với ID của mình, nó ở bên PHẢI (TYPE_SENT)
        
        return if (message.senderId == currentUserId) {
            TYPE_SENT
        } else {
            TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_SENT) {
            ViewHolder.Sent(ItemMessageSentBinding.inflate(inflater, parent, false))
        } else {
            ViewHolder.Received(ItemMessageReceivedBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val message = getItem(position)
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val time = sdf.format(Date(message.timestamp))

        when (holder) {
            is ViewHolder.Sent -> {
                holder.binding.tvMessage.text = message.message
                holder.binding.tvTime.text = time
            }
            is ViewHolder.Received -> {
                holder.binding.tvMessage.text = message.message
                holder.binding.tvTime.text = time
            }
        }
    }

    sealed class ViewHolder(binding: ViewBinding) : RecyclerView.ViewHolder(binding.root) {
        class Sent(val binding: ItemMessageSentBinding) : ViewHolder(binding)
        class Received(val binding: ItemMessageReceivedBinding) : ViewHolder(binding)
    }
}

class MessageDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
    override fun areItemsTheSame(old: ChatMessage, new: ChatMessage) = old.id == new.id
    override fun areContentsTheSame(old: ChatMessage, new: ChatMessage) = old == new
}
