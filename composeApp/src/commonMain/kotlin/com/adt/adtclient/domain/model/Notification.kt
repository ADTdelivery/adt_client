package com.adt.adtclient.domain.model

data class Notification(
    val id: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val deepLink: String?,
    val externalUrl: String?,
    val linkType: LinkType,
    val read: Boolean,
    val createdAt: String
)

enum class NotificationType { PAYMENT_DUE, PROMOTION, SYSTEM, INFO, MAINTENANCE }
enum class LinkType { DEEP_LINK, EXTERNAL, WHATSAPP,  NONE }
