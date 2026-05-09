package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.LoginResult

interface AuthRepository {
    suspend fun login(plate: String): Result<LoginResult>
    suspend fun logout(plate: String, deviceId: String): Result<Unit>
    suspend fun registerFcm(fcmToken: String, platform: String, deviceId: String, deviceName: String, deviceOs: String, appVersion: String): Result<Unit>
}
