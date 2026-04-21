package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.AppVersion

interface AppVersionRepository {
    suspend fun checkVersion(): Result<AppVersion>
}
