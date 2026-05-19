package com.adt.adtclient.domain.repository

import com.adt.adtclient.data.dto.RegisterPapeletaRequest
import com.adt.adtclient.domain.model.Papeleta

interface PapeletasRepository {
    suspend fun getPapeletas(vehicleId: Long): Result<List<Papeleta>>
    suspend fun registerPapeleta(request: RegisterPapeletaRequest): Result<Unit>
}

