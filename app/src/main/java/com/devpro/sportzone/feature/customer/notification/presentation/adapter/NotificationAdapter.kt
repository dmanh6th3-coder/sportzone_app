package com.devpro.sportzone.feature.customer.notification.presentation.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sportzone.databinding.ItemNotificationBinding
import com.devpro.sportzone.feature.customer.notification.domain.model.NotificationModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationAdapter(
    private val onItemClick: (NotificationModel) -> Unit
) : ListAdapter<NotificationModel, NotificationAdapter.ViewHolder>(NotificationDiffCallback()) {

    class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = getItem(position)
        with(holder.binding) {
            tvTitle.text = notification.title
            tvMessage.text = notification.message
            
            val sdf = SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault())
            tvTime.text = sdf.format(Date(notification.createdAt))

            viewUnread.visibility = if (notification.isRead) View.GONE else View.VISIBLE
            layoutContainer.setBackgroundColor(if (notification.isRead) Color.WHITE else Color.parseColor("#F3E5F5"))

            root.setOnClickListener { onItemClick(notification) }
        }
    }
}

class NotificationDiffCallback : DiffUtil.ItemCallback<NotificationModel>() {
    override fun areItemsTheSame(old: NotificationModel, new: NotificationModel) = old.id == new.id
    override fun areContentsTheSame(old: NotificationModel, new: NotificationModel) = old == new
}
