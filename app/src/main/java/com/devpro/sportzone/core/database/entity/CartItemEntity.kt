package com.devpro.sportzone.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_table")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val imageUrl: String,
    val variantInfo: String
)
