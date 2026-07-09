package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.AppImage
import kotlinx.serialization.Serializable

@Serializable
data class AppImageDto(
    val code: String = "",
    val name: String = "",
    val description: String? = null,
    val imageUrl: String = "",
    val updatedAt: String = ""
)

fun AppImageDto.toDomain() = AppImage(
    code = code,
    name = name,
    description = description,
    imageUrl = imageUrl,
    updatedAt = updatedAt
)
