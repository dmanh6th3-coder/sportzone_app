package com.devpro.sportzone.feature.customer.cart.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem
import com.devpro.sportzone.feature.customer.cart.domain.repository.CartRepository
import com.devpro.sportzone.feature.customer.cart.domain.usecase.GetCartUseCase
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    getCartUseCase: GetCartUseCase,
    private val repository: CartRepository
) : ViewModel() {

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds = _selectedIds.asStateFlow()

    // Gộp dữ liệu từ DB và trạng thái chọn thành 1 luồng duy nhất
    val cartItems: StateFlow<List<CartItem>> = getCartUseCase()
        .combine(_selectedIds) { items, selectedIds ->
            items.map { it.copy(isSelected = it.id in selectedIds) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPrice: StateFlow<Double> = cartItems.map { items ->
        items.filter { it.isSelected }.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val selectedCount = _selectedIds.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun toggleSelection(itemId: String) {
        _selectedIds.update { current ->
            if (itemId in current) current - itemId else current + itemId
        }
    }

    fun toggleSelectAll(isSelected: Boolean) {
        if (isSelected) {
            _selectedIds.value = cartItems.value.map { it.id }.toSet()
        } else {
            _selectedIds.value = emptySet()
        }
    }

    fun updateQuantity(itemId: String, newQty: Int) {
        viewModelScope.launch {
            repository.updateQuantity(itemId, newQty)
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            val toDelete = cartItems.value.filter { it.isSelected }
            toDelete.forEach { repository.removeFromCart(it) }
            _selectedIds.value = emptySet()
        }
    }

    fun deleteItem(item: CartItem) {
        viewModelScope.launch {
            repository.removeFromCart(item)
        }
    }

    fun checkoutSelected(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val selectedItems = cartItems.value.filter { it.isSelected }
            val db = FirebaseFirestore.getInstance()
            
            selectedItems.forEach { item ->
                // Increment soldCount in Firestore
                db.collection("products").document(item.id)
                    .update("soldCount", com.google.firebase.firestore.FieldValue.increment(item.quantity.toLong()))
            }
            
            // Remove from cart after checkout
            selectedItems.forEach { repository.removeFromCart(it) }
            _selectedIds.value = emptySet()
            onSuccess()
        }
    }
}
