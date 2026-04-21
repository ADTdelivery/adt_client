package com.adt.adtclient.domain.model

data class Document(
    val id: String,
    val name: String,
    val type: DocumentType,
    val mimeType: String,
    val sizeKb: Int,
    val url: String,
    val urlExpiresAt: String,
    val uploadedAt: String
)

enum class DocumentType { CONTRACT, ID, GUARANTEE, OTHER }
