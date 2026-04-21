package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.repository.NotificationRepository
import com.adt.adtclient.domain.repository.NotificationsResult

class NotificationRepositoryImpl(
    private val apiService: ApiService
) : NotificationRepository {

    override suspend fun getNotifications(page: Int, pageSize: Int): Result<NotificationsResult> = runCatching {
        val response = apiService.getNotifications(page, pageSize)
        if (response.success) {
            val data = response.data ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Data vacía")
            NotificationsResult(
                notifications = data.notifications.map { it.toDomain() },
                unreadCount = data.unreadCount,
                pagination = response.meta?.pagination
            )
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> = runCatching {
        val response = apiService.markNotificationRead(notificationId)
        if (!response.success) {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }
}
