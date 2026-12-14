package com.devpro.sportzone.core.domain.usecase

import com.devpro.sportzone.core.domain.repository.OrderRepository
import javax.inject.Inject

class GetOrdersUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    operator fun invoke(userId: String) = repository.getOrders(userId)
}
