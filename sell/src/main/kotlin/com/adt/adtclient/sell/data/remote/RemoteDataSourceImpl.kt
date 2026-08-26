package com.adt.adtclient.sell.data.remote

import com.adt.adtclient.sell.data.remote.dto.DeviceInfoDto
import com.adt.adtclient.sell.data.remote.dto.TokenCreateRequestDto
import com.adt.adtclient.sell.data.remote.dto.TokenCreateResponseDataDto

class RemoteDataSourceImpl(private val apiService: ApiService) {

    suspend fun createToken(
        db: String,
        login: String,
        password: String,
        deviceInfo: DeviceInfoDto,
        daysValid: Int = 30
    ): TokenCreateResponseDataDto {
        val req = TokenCreateRequestDto(
            db = db,
            login = login,
            password = password,
            deviceInfo = deviceInfo,
            daysValid = daysValid
        )
        val resp = apiService.createToken(req)
        if (resp.result == null) throw IllegalStateException("Empty result from server")
        if (!resp.result.success) throw Exception("Token creation failed: ${resp.result.error}")
        return resp.result.data ?: throw IllegalStateException("No data in response")
    }
}
