package com.devpro.sportzone.feature.authentication.domain.usecase

import com.devpro.sportzone.feature.authentication.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(email: String, password: String) = repository.login(email, password)
}
