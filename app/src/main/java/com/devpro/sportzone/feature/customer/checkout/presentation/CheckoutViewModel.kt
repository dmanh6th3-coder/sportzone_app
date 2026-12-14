package com.devpro.sportzone.feature.customer.checkout.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.model.UserProfile
import com.devpro.sportzone.core.domain.usecase.PlaceOrderUseCase
import com.devpro.sportzone.core.domain.usecase.user.GetUserProfileUseCase
import com.devpro.sportzone.core.domain.usecase.user.UpdateUserAddressUseCase
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val placeOrderUseCase: PlaceOrderUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserAddressUseCase: UpdateUserAddressUseCase,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _orderState = MutableSharedFlow<Resource<Unit>>()
    val orderState: SharedFlow<Resource<Unit>> = _orderState.asSharedFlow()

    private val _userProfileState = MutableStateFlow<Resource<UserProfile>>(Resource.Loading())
    val userProfileState: StateFlow<Resource<UserProfile>> = _userProfileState.asStateFlow()

    private val _updateAddressState = MutableSharedFlow<Resource<Unit>>()
    val updateAddressState: SharedFlow<Resource<Unit>> = _updateAddressState.asSharedFlow()

    val currentUid: String?
        get() = firebaseAuth.currentUser?.uid

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val uid = currentUid ?: run {
            _userProfileState.value = Resource.Error("Chưa đăng nhập")
            return
        }
        viewModelScope.launch {
            getUserProfileUseCase(uid).collect { resource ->
                _userProfileState.value = resource
            }
        }
    }

    fun updateAddress(newAddress: String) {
        val uid = currentUid ?: return
        viewModelScope.launch {
            _updateAddressState.emit(Resource.Loading())
            val result = updateUserAddressUseCase(uid, newAddress)
            _updateAddressState.emit(result)
        }
    }

    fun placeOrder(order: Order) {
        viewModelScope.launch {
            _orderState.emit(Resource.Loading())
            val result = placeOrderUseCase(order)
            _orderState.emit(result)
        }
    }
}
