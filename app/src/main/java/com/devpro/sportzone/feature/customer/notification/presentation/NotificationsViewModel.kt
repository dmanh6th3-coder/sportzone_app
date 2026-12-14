package com.devpro.sportzone.feature.customer.notification.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.datastore.TokenManager
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.devpro.sportzone.feature.customer.notification.domain.model.NotificationModel
import com.devpro.sportzone.feature.customer.notification.domain.usecase.GetNotificationsUseCase
import com.devpro.sportzone.feature.customer.notification.domain.usecase.GetOrderByIdUseCase
import com.devpro.sportzone.feature.customer.notification.domain.usecase.MarkNotificationReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markNotificationReadUseCase: MarkNotificationReadUseCase,
    private val getOrderByIdUseCase: GetOrderByIdUseCase
) : ViewModel() {

    private val _notificationsState = MutableStateFlow<Resource<List<NotificationModel>>>(Resource.Loading())
    val notificationsState: StateFlow<Resource<List<NotificationModel>>> = _notificationsState.asStateFlow()

    init {
        fetchNotifications()
    }

    private fun fetchNotifications() {
        viewModelScope.launch {
            val userId = tokenManager.authToken.first() ?: return@launch
            getNotificationsUseCase(userId).collect { resource ->
                _notificationsState.value = resource
            }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            markNotificationReadUseCase(notificationId)
        }
    }

    suspend fun getOrderById(orderId: String): Order? {
        val resource = getOrderByIdUseCase(orderId)
        return if (resource is Resource.Success) resource.data else null
    }
}
