package com.adt.adtclient.core.ui

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.storage.SessionManager

/**
 * Intercepts TOKEN_EXPIRED / TOKEN_INVALID / TOKEN_MISSING from any ViewModel.
 * Returns true if the error was handled globally (session wiped + navigation triggered).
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
                // Same as a manual logout: this account's session is dead,
                // so nothing from it (SharedPreferences/NSUserDefaults data +
                // in-memory caches) should linger on the device — see
                // SessionManager.clearSession().
                sessionManager.clearSession()
                onNavigateToLogin()
                true
            }
            else -> false
        }
    }
}
