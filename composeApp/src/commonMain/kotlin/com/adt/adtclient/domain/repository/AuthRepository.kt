package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.LoginEmailResult
import com.adt.adtclient.domain.model.LoginResult

interface AuthRepository {
    // `password` obligatorio desde 2026-08-25 — para un usuario con placa es
    // su documento de identidad (DNI/CE), no una contraseña elegida. Ver
    // context/registrar-cliente-servicios-implementados.md sección 4.
    suspend fun login(plate: String, password: String): Result<LoginResult>
    suspend fun loginEmail(email: String, password: String): Result<LoginEmailResult>
    suspend fun logout(plate: String, deviceId: String): Result<Unit>
    suspend fun registerFcm(fcmToken: String, platform: String, deviceId: String, deviceName: String, deviceOs: String, appVersion: String): Result<Unit>
}
