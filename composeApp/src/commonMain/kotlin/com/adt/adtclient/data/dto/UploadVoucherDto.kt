package com.adt.adtclient.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class UploadVoucherRequest(
    val cuota_id: String,
    val cuenta_id: String,
    val voucher_image: String
)

@Serializable
data class UploadVoucherResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: JsonElement? = null
)
