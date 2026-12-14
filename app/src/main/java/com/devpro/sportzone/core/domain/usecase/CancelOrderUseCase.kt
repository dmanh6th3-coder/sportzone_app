package com.devpro.sportzone.core.domain.usecase

import com.devpro.sportzone.core.domain.repository.OrderRepository
import javax.inject.Inject

class CancelOrderUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend operator fun invoke(orderId: String) = repository.cancelOrder(orderId)
}
