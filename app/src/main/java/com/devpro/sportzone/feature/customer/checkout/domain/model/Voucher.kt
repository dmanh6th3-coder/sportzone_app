package com.devpro.sportzone.feature.customer.checkout.domain.model

data class Voucher(
    val id: String = "",
    val code: String = "",
    val discountAmount: Double = 0.0,
    val minOrderAmount: Double = 0.0,
    val description: String = "",
    val isShippingVoucher: Boolean = false
)
