package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequestDto(
    val db: String,
    val login: String,
    val password: String
)
