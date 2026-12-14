package com.devpro.sportzone.feature.admin.customer.presentation.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.devpro.sportzone.R
import com.devpro.sportzone.databinding.ItemAdminUserBinding
import com.devpro.sportzone.feature.admin.customer.domain.model.AdminUser

class AdminUserAdapter(
    private val onUserClick: (AdminUser) -> Unit
) : ListAdapter<AdminUser, AdminUserAdapter.ViewHolder>(UserDiffCallback()) {

    class ViewHolder(val binding: ItemAdminUserBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = getItem(position)
        with(holder.binding) {
            tvUserName.text = user.name
            tvUserEmail.text = user.email
            tvRole.text = user.role
            
            ivUserAvatar.load(user.avatarUrl) {
                placeholder(R.drawable.img_placeholder)
                error(R.drawable.img_placeholder)
                transformations(CircleCropTransformation())
            }
            
            val isVerified = user.role == "admin" || user.isProtected
            ivVerified.visibility = if (isVerified) android.view.View.VISIBLE else android.view.View.GONE
            
            root.setOnClickListener { onUserClick(user) }
        }
    }
}

class UserDiffCallback : DiffUtil.ItemCallback<AdminUser>() {
    override fun areItemsTheSame(old: AdminUser, new: AdminUser) = old.uid == new.uid
    override fun areContentsTheSame(old: AdminUser, new: AdminUser) = old == new
}
