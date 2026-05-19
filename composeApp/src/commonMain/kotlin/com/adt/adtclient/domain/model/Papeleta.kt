package com.adt.adtclient.domain.model

data class Papeleta(
    val id: Long,
    val numero: String,
    val fecha: String,
    val monto: Double,
    val vehicleId: Long,
    val fotosCount: Int,
    val fotoUrls: List<String>
)

