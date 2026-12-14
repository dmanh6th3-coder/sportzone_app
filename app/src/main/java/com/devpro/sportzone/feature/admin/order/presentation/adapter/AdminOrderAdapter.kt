package com.devpro.sportzone.feature.admin.order.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.ItemAdminOrderBinding
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.devpro.sportzone.feature.customer.checkout.presentation.CheckoutProductAdapter
import com.devpro.sportzone.feature.customer.order.presentation.adapter.OrderDiffCallback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminOrderAdapter(
    private val onConfirmClick: (Order) -> Unit,
    private val onRejectClick: (Order) -> Unit
) : ListAdapter<Order, AdminOrderAdapter.ViewHolder>(OrderDiffCallback()) {

    class ViewHolder(val binding: ItemAdminOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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

            tvTotalPrice.text = "Tổng tiền: ${PriceUtils.formatPrice(order.totalAmount)}"
            tvCustomerInfo.text = "Khách hàng: ${order.customerName} - ${order.customerPhone}"
            tvAddress.text = "Địa chỉ: ${order.address}"

            rvOrderProducts.adapter = CheckoutProductAdapter(order.items)
            rvOrderProducts.layoutManager = LinearLayoutManager(holder.itemView.context)

            // Hiện lý do nếu đã bị từ chối
            if (order.status == "Đã từ chối") {
                tvRejectionReason.visibility = View.VISIBLE
                tvRejectionReason.text = "Lý do từ chối: ${order.rejectionReason}"
                layoutButtons.visibility = View.GONE
            } else if (order.status == "Đã xác nhận") {
                tvRejectionReason.visibility = View.GONE
                layoutButtons.visibility = View.GONE
            } else {
                tvRejectionReason.visibility = View.GONE
                layoutButtons.visibility = View.VISIBLE
            }

            btnConfirm.setOnClickListener { onConfirmClick(order) }
            btnReject.setOnClickListener { onRejectClick(order) }
        }
    }
}
