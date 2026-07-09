package com.adt.adtclient.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.repository.AppImageRepository
import com.adt.adtclient.domain.repository.AuthRepository
import com.adt.adtclient.domain.repository.LoanRepository
import com.adt.adtclient.domain.util.PlateValidator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val loanRepository: LoanRepository,
    private val sessionManager: SessionManager,
    private val platformActions: com.adt.adtclient.core.platform.PlatformActions,
    private val deviceInfoProvider: com.adt.adtclient.core.network.DeviceInfoProvider,
    private val appImageRepository: AppImageRepository,
) : ViewModel() {

    companion object {
        private const val HERO_IMAGE_CODE = "LOGIN"
    }

    data class LoginUiState(
        val plateInput: String = "",
        val isButtonEnabled: Boolean = false,
        val isLoading: Boolean = false,
        val fieldError: String? = null,
        val navigateToHome: Boolean = false,
        val heroImageUrl: String? = null
    )

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Global errors (no network, 500) → shown via Dialog
    private val _globalError = MutableSharedFlow<String>()
    val globalError = _globalError.asSharedFlow()

    init {
        loadHeroImage()
    }

    private fun loadHeroImage() {
        viewModelScope.launch {
            appImageRepository.getAppImage(HERO_IMAGE_CODE)
                .onSuccess { image ->
                    _uiState.update { it.copy(heroImageUrl = image.imageUrl) }
                }
                .onFailure {
                    // Keep heroImageUrl null — UI falls back to the local drawable
                }
        }
    }

    fun onPlateChanged(raw: String) {
        val filtered = PlateValidator.filterInput(raw)
        _uiState.update {
            it.copy(
                plateInput = filtered,
                isButtonEnabled = PlateValidator.isValidForDisplay(filtered),
                fieldError = null
            )
        }
    }

    fun onLoginClicked() {
        if (!_uiState.value.isButtonEnabled || _uiState.value.isLoading) return
        val plate = PlateValidator.formatForApi(_uiState.value.plateInput)

        _uiState.update { it.copy(isLoading = true, isButtonEnabled = false) }

        viewModelScope.launch {
            // Step 1: Login to get token
            authRepository.login(plate)
                .onSuccess { loginResult ->
                    // Save token and plate immediately
                    sessionManager.saveToken(loginResult.token)
                    sessionManager.savePlate(plate)
                    // Save vehicle id if present in login result (domain uses Int vehicleId)
                    try {
                        val vid = loginResult.vehicleId
                        if (vid > 0) {
                            sessionManager.saveVehicleId(vid.toLong())
                        }
                    } catch (_: Exception) {
                        // ignore parse/save errors; vehicle id is optional
                    }


                    // Step 2: Fetch loan data using the token
                    loanRepository.getLoanByPlate(plate)
                        .onSuccess { loan ->
                            // Save customer info for profile
                            loan.customer.let { c ->
                                sessionManager.saveCustomerInfo(
                                    name = c.fullName,
                                    phone = c.phone,
                                    address = c.address,
                                    nationality = c.nationality,
                                    maritalStatus = c.maritalStatus.name
                                )
                            }

                            // Step 3: Register FCM token (fire and forget)
                            platformActions.getFcmToken { fcmToken ->
                                if (!fcmToken.isNullOrEmpty()) {
                                    val headers = deviceInfoProvider.getHeaders(sessionManager)
                                    viewModelScope.launch {
                                        authRepository.registerFcm(
                                            fcmToken = fcmToken,
                                            platform = headers["X-Platform"] ?: "unknown",
                                            deviceId = sessionManager.getDeviceId(),
                                            deviceName = headers["X-Device-Model"] ?: "unknown",
                                            deviceOs = headers["X-Device-OS"] ?: "unknown",
                                            appVersion = headers["X-App-Version"] ?: "1.0.0"
                                        )
                                    }
                                }
                            }

                            _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                        }
                        .onFailure { _ ->
                            // Loan failed but token is saved — still navigate to home
                            _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                        }
                }
                .onFailure { error ->
                    val apiCode = (error as? ApiException)?.code
                    val fieldMsg = when (apiCode) {
                        ApiErrorCodes.PLATE_NOT_FOUND -> "Placa no registrada. Verifica e intenta nuevamente."
                        ApiErrorCodes.PLATE_INVALID_FORMAT -> "Formato de placa inválido."
                        ApiErrorCodes.RATE_LIMIT_EXCEEDED -> "Demasiados intentos. Espera unos minutos."
                        else -> null
                    }
                    if (fieldMsg != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isButtonEnabled = true,
                                fieldError = fieldMsg
                            )
                        }
                    } else {
                        // Network error or 500 → global dialog
                        _uiState.update { it.copy(isLoading = false, isButtonEnabled = true) }
                        _globalError.emit(error.message ?: "Error inesperado")
                    }
                }
        }
    }

    fun onNavigateToHomeConsumed() {
        _uiState.update { it.copy(navigateToHome = false) }
    }
}
