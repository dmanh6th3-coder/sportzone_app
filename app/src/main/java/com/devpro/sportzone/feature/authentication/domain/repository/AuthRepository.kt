package com.devpro.sportzone.feature.authentication.domain.repository

import com.devpro.sportzone.core.common.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun register(email: String, password: String, name: String): Flow<Resource<String>>
    fun login(email: String, password: String): Flow<Resource<String>>
    fun getUserRole(uid: String): Flow<Resource<String>>
}
