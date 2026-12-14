package com.devpro.sportzone.core.domain.usecase.user

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.repository.UserRepository
import javax.inject.Inject

class UpdateUserProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        uid: String,
        name: String,
        phone: String,
        dob: String,
        address: String
    ): Resource<Unit> {
        return userRepository.updateUserProfile(uid, name, phone, dob, address)
    }
}

