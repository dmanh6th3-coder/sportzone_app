package com.devpro.sportzone.feature.customer.cart.domain.usecase

import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem
import com.devpro.sportzone.feature.customer.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCartItemsUseCase @Inject constructor(
    private val repository: CartRepository
) {
    operator fun invoke(): Flow<List<CartItem>> {
        return repository.getCartItems()
    }
}
