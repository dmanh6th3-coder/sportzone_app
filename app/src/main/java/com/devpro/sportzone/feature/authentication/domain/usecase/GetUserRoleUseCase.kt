package com.devpro.sportzone.feature.authentication.domain.usecase

import com.devpro.sportzone.feature.authentication.domain.repository.AuthRepository
import javax.inject.Inject

class GetUserRoleUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(uid: String) = repository.getUserRole(uid)
}
