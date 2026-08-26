package com.adt.adtclient.sell.presentation.login

import com.adt.adtclient.sell.domain.model.LoginResult

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isValid: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val success: LoginResult? = null
)
