package com.devpro.sportzone.feature.customer.notification.domain.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.devpro.sportzone.feature.customer.notification.domain.model.NotificationModel
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(userId: String): Flow<Resource<List<NotificationModel>>>
    suspend fun markAsRead(notificationId: String): Resource<Unit>
    suspend fun getOrderById(orderId: String): Resource<Order?>
}

