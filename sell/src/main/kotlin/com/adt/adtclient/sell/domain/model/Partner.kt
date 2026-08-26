package com.adt.adtclient.sell.domain.model

data class Partner(
    val id: Int,
    val name: String,
    val documentNumber: String,
    val nationality: String?,
    val occupation: String?,
    val mobile: String
)
