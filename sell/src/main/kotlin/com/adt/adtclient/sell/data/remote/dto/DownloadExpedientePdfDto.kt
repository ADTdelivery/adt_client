package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

data class DownloadExpedientePdfRequestDto(
    @Json(name = "expediente_id")
    val expedienteId: Int
)

data class DownloadExpedientePdfDataDto(
    @Json(name = "expediente_id")
    val expedienteId: Int,
    @Json(name = "filename")
    val filename: String,
    @Json(name = "mimetype")
    val mimetype: String,
    @Json(name = "size")
    val size: Int,
    @Json(name = "content_base64")
    val contentBase64: String
)


