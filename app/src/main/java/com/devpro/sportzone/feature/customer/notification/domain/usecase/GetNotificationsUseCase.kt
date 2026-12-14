package com.devpro.sportzone.feature.customer.notification.domain.usecase

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.customer.notification.domain.model.NotificationModel
import com.devpro.sportzone.feature.customer.notification.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    operator fun invoke(userId: String): Flow<Resource<List<NotificationModel>>> {
        return notificationRepository.getNotifications(userId)
    }
}

