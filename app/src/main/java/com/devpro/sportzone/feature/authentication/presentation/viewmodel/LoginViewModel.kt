package com.devpro.sportzone.feature.authentication.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.authentication.domain.usecase.GetUserRoleUseCase
import com.devpro.sportzone.feature.authentication.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val getUserRoleUseCase: GetUserRoleUseCase
) : ViewModel() {

    private val _loginState = MutableSharedFlow<Resource<String>>()
    val loginState = _loginState.asSharedFlow()

    private val _roleState = MutableSharedFlow<Resource<String>>()
    val roleState = _roleState.asSharedFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            loginUseCase(email, password).collect { resource ->
                _loginState.emit(resource)
                if (resource is Resource.Success) {
                    fetchUserRole(resource.data ?: "")
                }
            }
        }
    }

    private fun fetchUserRole(uid: String) {
        viewModelScope.launch {
            getUserRoleUseCase(uid).collect { resource ->
                _roleState.emit(resource)
            }
        }
    }
}
