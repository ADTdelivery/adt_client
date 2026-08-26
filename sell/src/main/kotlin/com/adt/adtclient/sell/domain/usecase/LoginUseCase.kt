package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.domain.model.LoginResult
import com.adt.adtclient.sell.domain.repository.LoginRepository

class LoginUseCase(private val repository: LoginRepository) {
    suspend operator fun invoke(
        db: String,
        login: String,
        password: String,
        deviceId: String,
        deviceName: String,
        deviceOs: String,
        appVersion: String
    ): Result<LoginResult> {
        if (login.isBlank()) return Result.failure(IllegalArgumentException("username empty"))
        if (password.length < 6) return Result.failure(IllegalArgumentException("password too short"))
        return repository.login(db, login, password, deviceId, deviceName, deviceOs, appVersion)
    }
}
