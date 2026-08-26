package com.adt.adtclient.sell.presentation.login

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.sell.data.local.TokenManager
import com.adt.adtclient.sell.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _username = MutableStateFlow("")
    private val _password = MutableStateFlow("")
    private val _isPasswordVisible = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _success = MutableStateFlow<com.adt.adtclient.sell.domain.model.LoginResult?>(null)

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private fun updateUiState() {
        val username = _username.value
        val password = _password.value
        val visible = _isPasswordVisible.value
        val loading = _isLoading.value
        val err = _errorMessage.value
        val succ = _success.value
        val isValid = username.isNotBlank() && password.length >= 6
        _uiState.value = LoginUiState(
            username = username,
            password = password,
            isPasswordVisible = visible,
            isValid = isValid,
            isLoading = loading,
            errorMessage = err,
            success = succ
        )
    }

    fun onUsernameChanged(value: String) {
        _username.value = value
        _errorMessage.value = null
        updateUiState()
    }

    fun onPasswordChanged(value: String) {
        _password.value = value
        _errorMessage.value = null
        updateUiState()
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
        updateUiState()
    }

    fun onLoginClicked(db: String) {
        // prevent double submit
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            updateUiState()
            val username = _username.value
            val password = _password.value

            // Generate or retrieve device ID
            val deviceId = tokenManager.getToken() ?: UUID.randomUUID().toString()
            val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"
            val deviceOs = "Android ${Build.VERSION.RELEASE}"
            val appVersion = "1.0.0"

            val result = try {
                loginUseCase(db, username, password, deviceId, deviceName, deviceOs, appVersion)
            } catch (t: Throwable) {
                Result.failure<com.adt.adtclient.sell.domain.model.LoginResult>(t)
            }
            _isLoading.value = false
            result.fold(onSuccess = { loginResult ->
                // Save token and user info
                tokenManager.saveToken(loginResult.token)
                tokenManager.saveTokenExpiry(loginResult.expiry)
                tokenManager.saveUser(loginResult.uid, loginResult.name, loginResult.login)
                _success.value = loginResult
            }, onFailure = { t ->
                _errorMessage.value = t.message ?: "Login failed"
            })
            updateUiState()
        }
    }
}
