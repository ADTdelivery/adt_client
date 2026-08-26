package com.adt.adtclient.sell.domain.model

data class LoginResult(
    val uid: Int,
    val name: String,
    val token: String,
    val expiry: String,
    val login: String
)
