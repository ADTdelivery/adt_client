package com.adt.adtclient.sell.domain.repository

import com.adt.adtclient.sell.domain.model.LoginResult

interface LoginRepository {
    suspend fun login(
        db: String,
        login: String,
        password: String,
        deviceId: String,
        deviceName: String,
        deviceOs: String,
        appVersion: String
    ): Result<LoginResult>
}
