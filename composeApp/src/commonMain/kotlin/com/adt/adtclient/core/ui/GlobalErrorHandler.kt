package com.adt.adtclient.core.ui

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.storage.SessionManager

/**
 * Intercepts TOKEN_EXPIRED / TOKEN_INVALID / TOKEN_MISSING from any ViewModel.
 * Returns true if the error was handled globally (token cleared + navigation triggered).
 */
class GlobalErrorHandler(
    private val sessionManager: SessionManager
) {
    suspend fun handle(
        code: String,
        onNavigateToLogin: suspend () -> Unit
    ): Boolean {
        return when (code) {
            ApiErrorCodes.TOKEN_EXPIRED,
            ApiErrorCodes.TOKEN_INVALID,
            ApiErrorCodes.TOKEN_MISSING -> {
                sessionManager.clearToken()
                onNavigateToLogin()
                true
            }
            else -> false
        }
    }
}
