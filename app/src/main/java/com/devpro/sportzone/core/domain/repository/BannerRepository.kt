package com.devpro.sportzone.core.domain.repository

import com.devpro.sportzone.core.common.Resource
import kotlinx.coroutines.flow.Flow

interface BannerRepository {
    fun getHomeBanner(): Flow<Resource<String?>>
}

