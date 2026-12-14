package com.devpro.sportzone.feature.customer.order.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.usecase.CancelOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val cancelOrderUseCase: CancelOrderUseCase
) : ViewModel() {

    private val _cancelState = MutableSharedFlow<Resource<Unit>>()
    val cancelState = _cancelState.asSharedFlow()

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            _cancelState.emit(Resource.Loading())
            val result = cancelOrderUseCase(orderId)
            _cancelState.emit(result)
        }
    }
}
