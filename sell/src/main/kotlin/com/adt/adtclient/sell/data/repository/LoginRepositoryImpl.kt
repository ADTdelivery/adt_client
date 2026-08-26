package com.adt.adtclient.sell.data.repository

import com.adt.adtclient.sell.data.remote.RemoteDataSourceImpl
import com.adt.adtclient.sell.data.remote.dto.DeviceInfoDto
import com.adt.adtclient.sell.domain.model.LoginResult
import com.adt.adtclient.sell.domain.repository.LoginRepository

class LoginRepositoryImpl(private val remote: RemoteDataSourceImpl) : LoginRepository {
    override suspend fun login(
        db: String,
        login: String,
        password: String,
        deviceId: String,
        deviceName: String,
        deviceOs: String,
        appVersion: String
    ): Result<LoginResult> {
        return try {
            val deviceInfo = DeviceInfoDto(
                deviceId = deviceId,
                deviceName = deviceName,
                deviceOs = deviceOs,
                appVersion = appVersion
            )
            val data = remote.createToken(db, login, password, deviceInfo)
            Result.success(
                LoginResult(
                    uid = data.user.id,
                    name = data.user.name,
                    token = data.token,
                    expiry = data.expiry,
                    login = data.user.login
                )
            )
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}
