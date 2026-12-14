package com.devpro.sportzone.feature.admin.revenue.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*
import javax.inject.Inject

@HiltViewModel
class AdminRevenueViewModel @Inject constructor() : ViewModel() {

    private val _revenueState = MutableStateFlow<Resource<List<Order>>>(Resource.Loading())
    val revenueState: StateFlow<Resource<List<Order>>> = _revenueState.asStateFlow()

    init {
        fetchAllOrders()
    }

    private fun fetchAllOrders() {
        viewModelScope.launch {
            try {
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("orders")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val orders = snapshot.documents.mapNotNull { it.toObject(Order::class.java) }
                _revenueState.value = Resource.Success(orders)
            } catch (e: Exception) {
                _revenueState.value = Resource.Error(e.message ?: "Lỗi tải dữ liệu doanh thu")
            }
        }
    }
}
