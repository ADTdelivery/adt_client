package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.CapturaStatus

interface CapturaStatusRepository {
    suspend fun getCapturaStatus(plate: String): Result<CapturaStatus>
}
