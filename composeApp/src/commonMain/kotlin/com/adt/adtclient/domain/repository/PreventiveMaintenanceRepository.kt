package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.MaintenanceAtencionResult
import com.adt.adtclient.domain.model.MaintenanceOrigin
import com.adt.adtclient.domain.model.PendingMaintenanceItem

interface PreventiveMaintenanceRepository {
    suspend fun getPendientes(plate: String): Result<List<PendingMaintenanceItem>>
    suspend fun getOrigenes(): Result<List<MaintenanceOrigin>>
    suspend fun registerAtencion(
        plate: String,
        reglaId: Int,
        origenId: Int,
        observaciones: String?,
        kmAtencion: Double?
    ): Result<MaintenanceAtencionResult>
}
