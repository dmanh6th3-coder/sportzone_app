package com.devpro.sportzone.core.domain.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    suspend fun placeOrder(order: Order): Resource<Unit>
    fun getOrders(userId: String): Flow<Resource<List<Order>>>
    fun getAllOrders(): Flow<Resource<List<Order>>>
    suspend fun updateOrderStatus(orderId: String, status: String, reason: String = ""): Resource<Unit>
    suspend fun cancelOrder(orderId: String): Resource<Unit>
}
