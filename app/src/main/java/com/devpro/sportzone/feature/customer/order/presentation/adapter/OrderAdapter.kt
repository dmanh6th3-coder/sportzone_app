package com.devpro.sportzone.feature.customer.order.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.ItemOrderBinding
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.devpro.sportzone.feature.customer.checkout.presentation.CheckoutProductAdapter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter(
    private val onOrderClick: (Order) -> Unit
) : ListAdapter<Order, OrderAdapter.ViewHolder>(OrderDiffCallback()) {

    class ViewHolder(val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = getItem(position)
        with(holder.binding) {
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            tvOrderDate.text = "Ngày đặt: ${sdf.format(Date(order.createdAt))}"
            tvOrderStatus.text = order.status
            
            // Đổi màu trạng thái
            tvOrderStatus.setTextColor(when(order.status) {
                "Đã xác nhận" -> android.graphics.Color.parseColor("#4CAF50")
                "Đã từ chối" -> android.graphics.Color.parseColor("#F44336")
                else -> android.graphics.Color.parseColor("#FB8C00")
            })

            tvTotalPrice.text = PriceUtils.formatPrice(order.totalAmount)
            tvItemCount.text = "${order.items.size} sản phẩm"

            if (order.status == "Đã từ chối" && order.rejectionReason.isNotEmpty()) {
                tvRejectionReason.visibility = View.VISIBLE
                tvRejectionReason.text = "Lý do từ chối: ${order.rejectionReason}"
            } else {
                tvRejectionReason.visibility = View.GONE
            }

            rvOrderProducts.adapter = CheckoutProductAdapter(order.items)
            rvOrderProducts.layoutManager = LinearLayoutManager(holder.itemView.context)
            
            root.setOnClickListener { onOrderClick(order) }
        }
    }
}

class OrderDiffCallback : DiffUtil.ItemCallback<Order>() {
    override fun areItemsTheSame(old: Order, new: Order) = old.orderId == new.orderId
    override fun areContentsTheSame(old: Order, new: Order) = old == new
}
