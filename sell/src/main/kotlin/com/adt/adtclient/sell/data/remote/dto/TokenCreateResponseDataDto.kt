package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TokenCreateResponseDataDto(
    val token: String,
    val expiry: String,
    val user: TokenUserDto,
    @Json(name = "device_bound")
    val deviceBound: Boolean,
    val message: String
)

@JsonClass(generateAdapter = true)
data class TokenUserDto(
    val id: Int,
    val name: String,
    val login: String
)
