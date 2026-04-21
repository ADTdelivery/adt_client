package com.adt.adtclient.data.dto

import com.adt.adtclient.core.network.ApiMeta
import com.adt.adtclient.domain.model.LoginResult
import kotlinx.serialization.Serializable

/**
 * JSON-RPC envelope returned by POST /v1/auth/login
 */
@Serializable
data class JsonRpcResponse<T>(
    val jsonrpc: String = "2.0",
    val id: String? = null,
    val result: T? = null
)

/**
 * The "result" field inside the JSON-RPC envelope for login.
 */
@Serializable
data class LoginApiResult(
    val success: Boolean = false,
    val statusCode: Int = 0,
    val message: String = "",
    val data: LoginDataDto? = null,
    val error: LoginErrorDto? = null,
    val meta: ApiMeta? = null
)

@Serializable
data class LoginDataDto(
    val token: String = "",
    val vehicleId: Int = 0,
    val licensePlate: String = "",
    val partnerId: Int = 0,
    val partnerName: String = "",
    val expiresAt: String = ""
)

@Serializable
data class LoginErrorDto(
    val code: String = "",
    val message: String = ""
)

@Serializable
data class LoginRequest(
    val plate: String
)

fun LoginDataDto.toDomain() = LoginResult(
    token = token,
    vehicleId = vehicleId,
    licensePlate = licensePlate,
    partnerId = partnerId,
    partnerName = partnerName,
    expiresAt = expiresAt
)
