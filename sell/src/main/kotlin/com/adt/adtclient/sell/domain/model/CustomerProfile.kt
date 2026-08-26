package com.adt.adtclient.sell.domain.model

data class CustomerProfile(
    val partner: PartnerDetail,
    val expedientes: List<ExpedienteSimple>
)

data class PartnerDetail(
    val id: Int,
    val name: String,
    val documentNumber: String,
    val nationality: String?,
    val nationalityLabel: String?,
    val occupation: String?,
    val occupationLabel: String?,
    val phone: String?,
    val mobile: String?,
    val email: String?,
    val street: String?,
    val city: String?,
    val countryId: String?,
    val countryName: String?,
    val stateId: String?,
    val stateName: String?,
    val isVerified: Boolean = true, // Based on having required fields
    val lastSync: String? = null // We'll calculate this
)

data class ExpedienteSimple(
    val id: Int,
    val state: String,
    val stateLabel: String,
    val fecha: String,
    val vehiculo: String,
    val vehiculoLabel: String,
    val placa: String?,
    val chasis: String?,
    val asesor: Asesor, // Uses Asesor from Expediente.kt
    val totalAmount: String? = null, // Future enhancement
    val loanNumber: String // Format: LN-YYYY-XXXX
)

