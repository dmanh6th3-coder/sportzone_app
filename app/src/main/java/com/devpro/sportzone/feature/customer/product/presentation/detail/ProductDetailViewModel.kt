package com.devpro.sportzone.feature.customer.product.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem
import com.devpro.sportzone.feature.customer.cart.domain.usecase.AddToCartUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val addToCartUseCase: AddToCartUseCase,
    private val cartRepository: com.devpro.sportzone.feature.customer.cart.domain.repository.CartRepository
) : ViewModel() {

    suspend fun addToCart(id: String, name: String, price: Double) {
        val cartItem = CartItem(
            id = id,
            name = name,
            price = price,
            imageUrl = "",
            variantInfo = "Size: M | Màu: Đen", // Default for now
            quantity = 1
        )
        addToCartUseCase(cartItem)
    }
}
