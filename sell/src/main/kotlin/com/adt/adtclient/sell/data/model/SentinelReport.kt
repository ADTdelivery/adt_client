package com.adt.adtclient.sell.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SentinelReportRequest(
    @Json(name = "document_number") val documentNumber: String
)

@JsonClass(generateAdapter = true)
data class SentinelReportResponse(
    val jsonrpc: String,
    val id: String?,
    val result: SentinelReportResult
)

@JsonClass(generateAdapter = true)
data class SentinelReportResult(
    val success: Boolean,
    val data: SentinelReportData?
)

@JsonClass(generateAdapter = true)
data class SentinelReportData(
    val id: Int,
    @Json(name = "document_number") val documentNumber: String,
    @Json(name = "query_date") val queryDate: String,
    @Json(name = "query_user") val queryUser: String,
    val state: String,
    @Json(name = "image_base64") val imageBase64: String? = null, // Deprecated - for backward compatibility
    @Json(name = "image_filename") val imageFilename: String? = null, // Deprecated - for backward compatibility
    val images: List<SentinelReportImage>? = null,
    @Json(name = "image_count") val imageCount: Int? = null
)

@JsonClass(generateAdapter = true)
data class SentinelReportImage(
    val id: Int,
    @Json(name = "image_base64") val imageBase64: String,
    @Json(name = "image_filename") val imageFilename: String,
    val description: String,
    val sequence: Int
)

// Create Sentinel Report models
@JsonClass(generateAdapter = true)
data class CreateSentinelReportRequest(
    @Json(name = "document_number") val documentNumber: String,
    val images: List<CreateSentinelReportImage>,
    @Json(name = "query_user_id") val queryUserId: Int,
    @Json(name = "query_date") val queryDate: String
)

@JsonClass(generateAdapter = true)
data class CreateSentinelReportImage(
    @Json(name = "image_base64") val imageBase64: String,
    @Json(name = "image_filename") val imageFilename: String,
    val description: String,
    val sequence: Int
)

@JsonClass(generateAdapter = true)
data class CreateSentinelReportResponse(
    val jsonrpc: String,
    val id: String?,
    val result: CreateSentinelReportResult
)

@JsonClass(generateAdapter = true)
data class CreateSentinelReportResult(
    val success: Boolean,
    val error: String? = null,
    val message: String,
    val data: ExistingReportData? = null,
    @Json(name = "record_id") val recordId: Int? = null
)

@JsonClass(generateAdapter = true)
data class ExistingReportData(
    val id: Int,
    @Json(name = "query_date") val queryDate: String,
    @Json(name = "query_user") val queryUser: String
)

