package com.adt.adtclient.domain.model

data class AppImage(
    val code: String,
    val name: String,
    val description: String?,
    val imageUrl: String,
    val updatedAt: String
)
