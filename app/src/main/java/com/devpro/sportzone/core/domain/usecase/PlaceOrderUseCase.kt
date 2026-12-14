package com.devpro.sportzone.core.domain.usecase

import com.devpro.sportzone.core.domain.repository.OrderRepository
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import javax.inject.Inject

class PlaceOrderUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend operator fun invoke(order: Order) = repository.placeOrder(order)
}
