package com.adt.adtclient.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    sealed class LogoutState {
        object Idle : LogoutState()
        object ShowConfirmDialog : LogoutState()
        object Processing : LogoutState()
        object Done : LogoutState()
    }

    private val _logoutState = MutableStateFlow<LogoutState>(LogoutState.Idle)
    val logoutState: StateFlow<LogoutState> = _logoutState.asStateFlow()

    // Profile data (read-only from session)
    val customerName: String get() = sessionManager.getCustomerName()
    val customerPhone: String get() = sessionManager.getCustomerPhone()
    val customerAddress: String get() = sessionManager.getCustomerAddress()
    val plate: String get() = sessionManager.getPlate() ?: ""

    fun onLogoutClicked() { _logoutState.value = LogoutState.ShowConfirmDialog }
    fun onLogoutCancelled() { _logoutState.value = LogoutState.Idle }

    fun onLogoutConfirmed() {
        viewModelScope.launch {
            _logoutState.value = LogoutState.Processing

            // Capture what the API call needs BEFORE wiping local state below.
            val plateForApiCall = plate
            val deviceId = sessionManager.getDeviceId()

            // ══════════════════════════════════════════════════
            // GOLDEN RULE: wipe local state FIRST, then call API.
            // If server fails, client is already disconnected —
            // and nothing from the previous account lingers on the
            // device (SharedPreferences/NSUserDefaults session data +
            // in-memory caches).
            // ══════════════════════════════════════════════════
            sessionManager.clearSession()

            // Call server in background (non-blocking for navigation)
            runCatching {
                authRepository.logout(
                    plate = plateForApiCall,
                    deviceId = deviceId
                )
            }
            // Regardless of result → navigate to Login
            _logoutState.value = LogoutState.Done
        }
    }

    companion object {
        /**
         * Compute avatar initials from full name.
         * "Juan Ríos" → "JR", "Ana" → "AN", "" → "??"
         */
        fun getInitials(fullName: String): String {
            val parts = fullName.trim().split(" ").filter { it.isNotEmpty() }
            return when {
                parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
                parts.size == 1 -> parts[0].take(2)
                else -> "??"
            }.uppercase()
        }
    }
}
