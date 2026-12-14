package com.devpro.sportzone.feature.customer.notification.domain.usecase

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.devpro.sportzone.feature.customer.notification.domain.repository.NotificationRepository
import javax.inject.Inject

class GetOrderByIdUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(orderId: String): Resource<Order?> {
        return notificationRepository.getOrderById(orderId)
    }
}

