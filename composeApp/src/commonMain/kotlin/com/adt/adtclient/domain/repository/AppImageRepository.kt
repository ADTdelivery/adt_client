package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.AppImage

interface AppImageRepository {
    suspend fun getAppImage(code: String): Result<AppImage>
}
