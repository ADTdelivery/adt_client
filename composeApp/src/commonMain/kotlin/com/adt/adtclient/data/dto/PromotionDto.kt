package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.LinkType
import com.adt.adtclient.domain.model.Promotion
import kotlinx.serialization.Serializable

@Serializable
data class PromotionsResponseDto(
    val promotions: List<PromotionDto> = emptyList()
)

@Serializable
data class PromotionDto(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val imageUrl: String = "",
    val deepLink: String? = null,
    val externalUrl: String? = null,
    val linkType: String = "NONE",
    val activeFrom: String = "",
    val activeTo: String = "",
    val priority: Int = 0
)

fun PromotionDto.toDomain() = Promotion(
    id = id,
    title = title,
    body = body,
    imageUrl = imageUrl,
    deepLink = deepLink,
    externalUrl = externalUrl,
    linkType = try { LinkType.valueOf(linkType) } catch (_: Exception) { LinkType.NONE },
    activeFrom = activeFrom,
    activeTo = activeTo,
    priority = priority
)
