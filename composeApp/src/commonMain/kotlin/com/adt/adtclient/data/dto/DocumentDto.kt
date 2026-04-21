package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.Document
import com.adt.adtclient.domain.model.DocumentType
import kotlinx.serialization.Serializable

@Serializable
data class DocumentsResponseDto(
    val documents: List<DocumentDto> = emptyList()
)

@Serializable
data class DocumentDto(
    val id: String = "",
    val name: String = "",
    val type: String = "OTHER",
    val mimeType: String = "",
    val sizeKb: Int = 0,
    val url: String = "",
    val urlExpiresAt: String = "",
    val uploadedAt: String = ""
)

fun DocumentDto.toDomain() = Document(
    id = id,
    name = name,
    type = try { DocumentType.valueOf(type) } catch (_: Exception) { DocumentType.OTHER },
    mimeType = mimeType,
    sizeKb = sizeKb,
    url = url,
    urlExpiresAt = urlExpiresAt,
    uploadedAt = uploadedAt
)
