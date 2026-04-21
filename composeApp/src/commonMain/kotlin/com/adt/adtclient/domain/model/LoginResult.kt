package com.adt.adtclient.domain.model

data class LoginResult(
    val token: String,
    val vehicleId: Int,
    val licensePlate: String,
    val partnerId: Int,
    val partnerName: String,
    val expiresAt: String
)
