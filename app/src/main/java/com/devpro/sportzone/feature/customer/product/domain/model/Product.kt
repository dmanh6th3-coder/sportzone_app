package com.devpro.sportzone.feature.customer.product.domain.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val category: String = "",
    val rating: Double = 0.0,
    val stock: Int = 0,
    val discount: Int = 0,
    val soldCount: Int = 0,
    val sizes: String = "",
    val colors: String = "",
    val createdAt: Long = 0L
)
