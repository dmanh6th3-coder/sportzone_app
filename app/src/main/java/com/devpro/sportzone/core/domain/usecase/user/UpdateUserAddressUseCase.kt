package com.devpro.sportzone.core.domain.usecase.user

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.repository.UserRepository
import javax.inject.Inject

class UpdateUserAddressUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(uid: String, address: String): Resource<Unit> {
        return userRepository.updateUserAddress(uid, address)
    }
}

