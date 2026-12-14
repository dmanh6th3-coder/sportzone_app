package com.devpro.sportzone.feature.customer.messages.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devpro.sportzone.R
import com.devpro.sportzone.core.domain.model.ChatRoom
import com.devpro.sportzone.databinding.ItemChatRoomBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatRoomAdapter(
    private val onItemClick: (ChatRoom) -> Unit
) : ListAdapter<ChatRoom, ChatRoomAdapter.ViewHolder>(ChatRoomDiffCallback()) {

    class ViewHolder(val binding: ItemChatRoomBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChatRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val room = getItem(position)
        with(holder.binding) {
            tvName.text = room.receiverName
            tvLastMessage.text = room.lastMessage
            
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            tvTime.text = sdf.format(Date(room.lastMessageTimestamp))

            if (room.receiverAvatar.isNotEmpty()) {
                Glide.with(ivAvatar.context).load(room.receiverAvatar).circleCrop().into(ivAvatar)
            } else {
                ivAvatar.setImageResource(R.drawable.ic_profile)
            }

            root.setOnClickListener { onItemClick(room) }
        }
    }
}

class ChatRoomDiffCallback : DiffUtil.ItemCallback<ChatRoom>() {
    override fun areItemsTheSame(old: ChatRoom, new: ChatRoom) = old.id == new.id
    override fun areContentsTheSame(old: ChatRoom, new: ChatRoom) = old == new
}
