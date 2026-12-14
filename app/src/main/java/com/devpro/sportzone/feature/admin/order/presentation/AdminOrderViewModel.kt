package com.devpro.sportzone.feature.admin.order.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.repository.OrderRepository
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminOrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _ordersState = MutableStateFlow<Resource<List<Order>>>(Resource.Loading())
    val ordersState: StateFlow<Resource<List<Order>>> = _ordersState.asStateFlow()

    private val _updateState = MutableStateFlow<Resource<Unit>?>(null)
    val updateState: StateFlow<Resource<Unit>?> = _updateState.asStateFlow()

    init {
        fetchAllOrders()
    }

    private fun fetchAllOrders() {
        viewModelScope.launch {
            orderRepository.getAllOrders().collectLatest {
                _ordersState.value = it
            }
        }
    }

    fun confirmOrder(orderId: String) {
        viewModelScope.launch {
            _updateState.value = Resource.Loading()
            val result = orderRepository.updateOrderStatus(orderId, "Đã xác nhận")
            _updateState.value = result
        }
    }

    fun rejectOrder(orderId: String, reason: String) {
        viewModelScope.launch {
            _updateState.value = Resource.Loading()
            val result = orderRepository.updateOrderStatus(orderId, "Đã từ chối", reason)
            _updateState.value = result
        }
    }
}
