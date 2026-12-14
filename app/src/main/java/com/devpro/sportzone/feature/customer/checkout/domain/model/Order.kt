package com.devpro.sportzone.feature.customer.checkout.domain.model

import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem

data class Order(
    val orderId: String = "",
    val userId: String = "",
    val items: List<CartItem> = emptyList(),
    val subtotal: Double = 0.0,
    val shipPrice: Double = 0.0,
    val shipDiscount: Double = 0.0,
    val voucherDiscount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paymentMethod: String = "",
    val address: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val status: String = "Chờ xác nhận",
    val rejectionReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
