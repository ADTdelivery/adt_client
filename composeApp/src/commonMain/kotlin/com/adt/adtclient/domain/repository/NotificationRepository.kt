package com.adt.adtclient.domain.repository

import com.adt.adtclient.core.network.Pagination
import com.adt.adtclient.domain.model.Notification

data class NotificationsResult(
    val notifications: List<Notification>,
    val unreadCount: Int,
    val pagination: Pagination?
)

interface NotificationRepository {
    suspend fun getNotifications(page: Int = 1, pageSize: Int = 20): Result<NotificationsResult>
    suspend fun markAsRead(notificationId: String): Result<Unit>
}
