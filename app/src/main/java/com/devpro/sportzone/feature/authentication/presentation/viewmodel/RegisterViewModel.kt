package com.devpro.sportzone.feature.authentication.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.authentication.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _registerState = MutableSharedFlow<Resource<String>>()
    val registerState = _registerState.asSharedFlow()

    fun register(email: String, password: String, name: String) {
        viewModelScope.launch {
            registerUseCase(email, password, name).collect {
                _registerState.emit(it)
            }
        }
    }
}
