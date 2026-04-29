package com.adt.adtclient.domain.model

data class MaintenanceLine(
    val id: Long,
    val kmObjetivo: Int,
    val realizado: Boolean,
    val attachmentIds: List<Long> = emptyList(),
    val fechaInicio: String,
    val fechaFin: String
)
