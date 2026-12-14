package com.devpro.sportzone.core.domain.usecase.user

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.model.UserProfile
import com.devpro.sportzone.core.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(uid: String): Flow<Resource<UserProfile>> {
        return userRepository.getUserProfile(uid)
    }
}

