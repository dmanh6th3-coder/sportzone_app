package com.devpro.sportzone.feature.customer.notification.domain.model

data class NotificationModel(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "order", // order, promotion...
    val relatedId: String = "", // orderId
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
