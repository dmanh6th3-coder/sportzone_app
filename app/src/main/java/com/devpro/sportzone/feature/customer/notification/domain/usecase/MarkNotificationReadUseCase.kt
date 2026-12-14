package com.devpro.sportzone.feature.customer.notification.domain.usecase

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.customer.notification.domain.repository.NotificationRepository
import javax.inject.Inject

class MarkNotificationReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(notificationId: String): Resource<Unit> {
        return notificationRepository.markAsRead(notificationId)
    }
}

