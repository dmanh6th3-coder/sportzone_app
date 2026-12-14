package com.devpro.sportzone.feature.customer.cart.domain.usecase

import com.devpro.sportzone.feature.customer.cart.domain.repository.CartRepository
import javax.inject.Inject

class GetCartUseCase @Inject constructor(
    private val repository: CartRepository
) {
    operator fun invoke() = repository.getCartItems()
}
