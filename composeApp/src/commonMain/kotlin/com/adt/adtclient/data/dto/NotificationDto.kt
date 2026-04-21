package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.LinkType
import com.adt.adtclient.domain.model.Notification
import com.adt.adtclient.domain.model.NotificationType
import kotlinx.serialization.Serializable

@Serializable
data class NotificationsResponseDto(
    val unreadCount: Int = 0,
    val notifications: List<NotificationDto> = emptyList()
)

@Serializable
data class NotificationDto(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "INFO",
    val deepLink: String? = null,
    val externalUrl: String? = null,
    val linkType: String = "NONE",
    val read: Boolean = false,
    val createdAt: String = ""
)

fun NotificationDto.toDomain() = Notification(
    id = id,
    title = title,
    body = body,
    type = try { NotificationType.valueOf(type) } catch (_: Exception) { NotificationType.INFO },
    deepLink = deepLink,
    externalUrl = externalUrl,
    linkType = try { LinkType.valueOf(linkType) } catch (_: Exception) { LinkType.NONE },
    read = read,
    createdAt = createdAt
)
