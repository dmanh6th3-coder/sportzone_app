package com.devpro.sportzone.feature.customer.cart.domain.usecase

import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem
import com.devpro.sportzone.feature.customer.cart.domain.repository.CartRepository
import javax.inject.Inject

class AddToCartUseCase @Inject constructor(
    private val repository: CartRepository
) {
    suspend operator fun invoke(item: CartItem) = repository.addToCart(item)
}
