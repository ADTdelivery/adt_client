package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.MaintenanceLine

fun MaintenanceLineDto.toDomain(): MaintenanceLine = MaintenanceLine(
    id = this.id,
    kmObjetivo = this.km_objetivo,
    realizado = this.realizado,
    attachmentIds = this.attachment_ids,
    fechaInicio = this.fecha_inicio ?: "",
    fechaFin = this.fecha_fin ?: ""
)
