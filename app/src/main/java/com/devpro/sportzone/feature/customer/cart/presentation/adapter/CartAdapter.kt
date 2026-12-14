package com.devpro.sportzone.feature.customer.cart.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.ItemCartBinding
import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem

class CartAdapter(
    private val onItemSelected: (String) -> Unit,
    private val onQtyChanged: (String, Int) -> Unit
) : ListAdapter<CartItem, CartAdapter.ViewHolder>(CartDiffCallback()) {

    class ViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)

        with(holder.binding) {
            tvName.text = item.name
            tvPrice.text = PriceUtils.formatPrice(item.price)
            tvQuantity.text = item.quantity.toString()
            tvVariant.text = item.variantInfo

            // Dùng trực tiếp item.isSelected từ ViewModel truyền xuống
            cbSelect.setOnCheckedChangeListener(null)
            cbSelect.isChecked = item.isSelected
            cbSelect.setOnClickListener { onItemSelected(item.id) }

            // Quantity buttons
            ivMinus.setOnClickListener { if (item.quantity > 1) onQtyChanged(item.id, item.quantity - 1) }
            ivPlus.setOnClickListener { onQtyChanged(item.id, item.quantity + 1) }
        }
    }
}

class CartDiffCallback : DiffUtil.ItemCallback<CartItem>() {
    override fun areItemsTheSame(old: CartItem, new: CartItem) = old.id == new.id
    
    // Đảm bảo DiffUtil so sánh cả trạng thái isSelected để cập nhật giao diện khi click
    override fun areContentsTheSame(old: CartItem, new: CartItem) = old == new
}
