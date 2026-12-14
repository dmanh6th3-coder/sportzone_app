package com.devpro.sportzone.feature.customer.messages.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devpro.sportzone.R
import com.devpro.sportzone.databinding.ItemSearchUserBinding
import com.devpro.sportzone.feature.admin.customer.domain.model.AdminUser

class SearchUserAdapter(
    private val onItemClick: (AdminUser) -> Unit
) : ListAdapter<AdminUser, SearchUserAdapter.ViewHolder>(UserDiffCallback()) {

    class ViewHolder(val binding: ItemSearchUserBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSearchUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = getItem(position)
        with(holder.binding) {
            tvName.text = user.name
            
            if (user.avatarUrl.isNotEmpty()) {
                Glide.with(ivAvatar.context).load(user.avatarUrl).circleCrop().into(ivAvatar)
            } else {
                ivAvatar.setImageResource(R.drawable.ic_profile)
            }

            // Special UI for Protected Admins
            if (user.isProtected) {
                ivVerified.visibility = View.VISIBLE
                tvAdminTag.visibility = View.VISIBLE
                tvName.setTextColor(android.graphics.Color.parseColor("#7C2BE8"))
            } else {
                ivVerified.visibility = View.GONE
                tvAdminTag.visibility = View.GONE
                tvName.setTextColor(android.graphics.Color.BLACK)
            }

            root.setOnClickListener { onItemClick(user) }
        }
    }
}

class UserDiffCallback : DiffUtil.ItemCallback<AdminUser>() {
    override fun areItemsTheSame(old: AdminUser, new: AdminUser) = old.uid == new.uid
    override fun areContentsTheSame(old: AdminUser, new: AdminUser) = old == new
}
