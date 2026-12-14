package com.devpro.sportzone.core.domain.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUserProfile(uid: String): Flow<Resource<UserProfile>>
    suspend fun updateUserProfile(uid: String, name: String, phone: String, dob: String, address: String): Resource<Unit>
    suspend fun updateUserAddress(uid: String, address: String): Resource<Unit>
    suspend fun updateUserAvatar(uid: String, avatarUrl: String): Resource<Unit>
}

