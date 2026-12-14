package com.devpro.sportzone.core.domain.usecase.banner

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.repository.BannerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBannerUseCase @Inject constructor(
    private val bannerRepository: BannerRepository
) {
    operator fun invoke(): Flow<Resource<String?>> {
        return bannerRepository.getHomeBanner()
    }
}

