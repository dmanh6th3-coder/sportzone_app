package com.devpro.sportzone.feature.customer.cart.domain.model

data class CartItem(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0,
    val imageUrl: String = "",
    val variantInfo: String = "",
    val isSelected: Boolean = false
)
