package com.devpro.sportzone.feature.authentication.domain.usecase

import com.devpro.sportzone.feature.authentication.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(email: String, password: String, name: String) = 
        repository.register(email, password, name)
}
