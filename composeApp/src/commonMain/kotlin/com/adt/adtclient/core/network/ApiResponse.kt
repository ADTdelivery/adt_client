package com.adt.adtclient.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val statusCode: Int = 0,
    val message: String = "",
    val data: T? = null,
    val error: ApiError? = null,
    val meta: ApiMeta? = null
)

@Serializable
data class ApiError(
    val code: String,
    val message: String,
    val details: List<ErrorDetail>? = null
)

@Serializable
data class ErrorDetail(
    val field: String = "",
    val issue: String = "",
    val rejectedValue: String? = null
)

@Serializable
data class ApiMeta(
    val timestamp: String = "",
    val requestId: String = "",
    val pagination: Pagination? = null
)

@Serializable
data class Pagination(
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalItems: Int = 0,
    val totalPages: Int = 0,
    val hasNext: Boolean = false,
    val hasPrev: Boolean = false
)
