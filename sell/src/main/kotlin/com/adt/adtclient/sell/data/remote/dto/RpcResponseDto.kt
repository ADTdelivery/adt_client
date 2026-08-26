package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RpcResponseDto<T>(
    val jsonrpc: String? = null,
    val id: Any? = null,
    val result: ResultDto<T>? = null
)

@JsonClass(generateAdapter = true)
data class ResultDto<T>(
    val success: Boolean,
    val data: T? = null,
    val error: Any? = null
)
