package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginResponseDataDto(
    val uid: Int,
    val name: String
)
