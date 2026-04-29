package com.adt.adtclient.domain.repository

import com.adt.adtclient.data.dto.CreateMaintenanceRequest
import com.adt.adtclient.domain.model.MaintenanceLine

interface MaintenanceRepository {
    suspend fun getMaintenanceLines(vehicleId: Long): Result<List<MaintenanceLine>>
    suspend fun createMaintenance(request: CreateMaintenanceRequest): Result<Unit>
}
