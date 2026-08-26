package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.*
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.LoginEmailResult
import com.adt.adtclient.domain.model.LoginResult
import com.adt.adtclient.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val apiService: ApiService
) : AuthRepository {

    override suspend fun login(plate: String, password: String): Result<LoginResult> = runCatching {
        val rpcResponse = apiService.login(plate, password)
        val result = rpcResponse.result
            ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Respuesta vacía del servidor")

        if (result.success) {
            result.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Data de login vacía")
        } else {
            throw ApiException(
                result.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                result.error?.message ?: "Error desconocido en login"
            )
        }
    }

    override suspend fun loginEmail(email: String, password: String): Result<LoginEmailResult> = runCatching {
        val response = apiService.loginEmail(LoginEmailRequest(email = email, password = password))
        if (response.success) {
            response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Data de login vacía")
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido en login"
            )
        }
    }

    override suspend fun logout(plate: String, deviceId: String): Result<Unit> = runCatching {
        val response = apiService.logout(plate, deviceId)
        // 409 SESSION_ALREADY_CLOSED is NOT an error — session was already closed
        if (!response.success && response.error?.code != ApiErrorCodes.SESSION_ALREADY_CLOSED) {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }

    override suspend fun registerFcm(
        fcmToken: String,
        platform: String,
        deviceId: String,
        deviceName: String,
        deviceOs: String,
        appVersion: String
    ): Result<Unit> = runCatching {
        apiService.registerFcm(
            RegisterFcmRequest(
                fcmToken = fcmToken,
                platform = platform,
                deviceInfo = DeviceInfoDto(
                    deviceId = deviceId,
                    deviceName = deviceName,
                    deviceOs = deviceOs,
                    appVersion = appVersion
                )
            )
        )
    }
}
