package com.adt.adtclient.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.model.TipoUsuario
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

/**
 * Flag Placa/Correo (pedido explícito del usuario, 2026-08-25) — antes vivía
 * como estado puramente decorativo en `LoginScreen.kt` (`passwordInput`
 * local, sin conectar a nada); ahora que los dos backends existen
 * (`POST /v1/auth/login` con `password` + `POST /v1/auth/login-email`, ver
 * `context/registrar-cliente-servicios-implementados.md`) pasa a vivir acá,
 * porque decide qué endpoint se llama.
 */
enum class LoginMode { PLACA, CORREO }

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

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
        val mode: LoginMode = LoginMode.PLACA,
        val plateInput: String = "",
        // Modo PLACA: número de documento (DNI/CE) — así lo trata el
        // backend, no es una contraseña elegida por la persona. Modo
        // CORREO: contraseña real de la cuenta. Un solo campo compartido a
        // propósito (nunca se muestran los dos modos a la vez), se limpia
        // al cambiar de modo para no arrastrar un valor con el significado
        // equivocado de un modo al otro.
        val passwordInput: String = "",
        val emailInput: String = "",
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

    fun onModeChanged(mode: LoginMode) {
        _uiState.update {
            val next = it.copy(mode = mode, passwordInput = "", fieldError = null)
            next.copy(isButtonEnabled = computeButtonEnabled(next))
        }
    }

    fun onPlateChanged(raw: String) {
        val filtered = PlateValidator.filterInput(raw)
        _uiState.update {
            val next = it.copy(plateInput = filtered, fieldError = null)
            next.copy(isButtonEnabled = computeButtonEnabled(next))
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            val next = it.copy(passwordInput = value, fieldError = null)
            next.copy(isButtonEnabled = computeButtonEnabled(next))
        }
    }

    fun onEmailChanged(value: String) {
        _uiState.update {
            val next = it.copy(emailInput = value, fieldError = null)
            next.copy(isButtonEnabled = computeButtonEnabled(next))
        }
    }

    private fun computeButtonEnabled(state: LoginUiState): Boolean = when (state.mode) {
        LoginMode.PLACA -> PlateValidator.isValidForDisplay(state.plateInput) && state.passwordInput.isNotBlank()
        LoginMode.CORREO -> EMAIL_REGEX.matches(state.emailInput.trim()) && state.passwordInput.isNotBlank()
    }

    fun onLoginClicked() {
        val state = _uiState.value
        if (!state.isButtonEnabled || state.isLoading) return
        when (state.mode) {
            LoginMode.PLACA -> loginConPlaca(state)
            LoginMode.CORREO -> loginConCorreo(state)
        }
    }

    private fun loginConPlaca(state: LoginUiState) {
        val plate = PlateValidator.formatForApi(state.plateInput)
        val password = state.passwordInput

        _uiState.update { it.copy(isLoading = true, isButtonEnabled = false) }

        viewModelScope.launch {
            authRepository.login(plate, password)
                .onSuccess { loginResult ->
                    sessionManager.saveToken(loginResult.token)
                    sessionManager.savePlate(plate)
                    // Explícito: login por placa siempre es un usuario "con
                    // vehículo", nunca invitado — por si el dispositivo
                    // tenía una sesión de invitado previa sin cerrar sesión.
                    sessionManager.saveIsGuestUser(false)
                    try {
                        val vid = loginResult.vehicleId
                        if (vid > 0) sessionManager.saveVehicleId(vid.toLong())
                    } catch (_: Exception) {
                        // ignore parse/save errors; vehicle id is optional
                    }

                    loanRepository.getLoanByPlate(plate)
                        .onSuccess { loan ->
                            loan.customer.let { c ->
                                sessionManager.saveCustomerInfo(
                                    name = c.fullName,
                                    phone = c.phone,
                                    address = c.address,
                                    nationality = c.nationality,
                                    maritalStatus = c.maritalStatus.name
                                )
                            }
                            registrarFcmSiCorresponde()
                            _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                        }
                        .onFailure {
                            // Loan failed but token is saved — still navigate to home
                            _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                        }
                }
                .onFailure { error ->
                    val apiCode = (error as? ApiException)?.code
                    val fieldMsg = when (apiCode) {
                        ApiErrorCodes.PLATE_NOT_FOUND -> "Placa no registrada. Verifica e intenta nuevamente."
                        ApiErrorCodes.PLATE_INVALID_FORMAT -> "Formato de placa inválido."
                        // El backend responde el mismo código tanto si la placa no
                        // existe como si el documento no coincide (a propósito, no
                        // revela cuál de los dos falló). El mensaje dice "contraseña"
                        // en vez de "documento" (2026-08-25) para calzar con el campo
                        // de la UI, que ahora se llama "Contraseña" en ambos modos —
                        // ver LoginScreen.kt.
                        ApiErrorCodes.INVALID_CREDENTIALS -> "Placa o contraseña incorrectos."
                        ApiErrorCodes.RATE_LIMIT_EXCEEDED -> "Demasiados intentos. Espera unos minutos."
                        else -> null
                    }
                    if (fieldMsg != null) {
                        _uiState.update {
                            it.copy(isLoading = false, isButtonEnabled = true, fieldError = fieldMsg)
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, isButtonEnabled = true) }
                        _globalError.emit(error.message ?: "Error inesperado")
                    }
                }
        }
    }

    private fun loginConCorreo(state: LoginUiState) {
        val email = state.emailInput.trim()
        val password = state.passwordInput

        _uiState.update { it.copy(isLoading = true, isButtonEnabled = false) }

        viewModelScope.launch {
            authRepository.loginEmail(email, password)
                .onSuccess { resultado ->
                    sessionManager.saveToken(resultado.token)
                    sessionManager.saveIsGuestUser(resultado.tipoUsuario == TipoUsuario.INVITADO)

                    if (resultado.tipoUsuario == TipoUsuario.PLACA) {
                        val plate = resultado.licensePlate
                        if (!plate.isNullOrBlank()) {
                            sessionManager.savePlate(plate)
                            resultado.vehicleId?.let { if (it > 0) sessionManager.saveVehicleId(it.toLong()) }

                            loanRepository.getLoanByPlate(plate)
                                .onSuccess { loan ->
                                    loan.customer.let { c ->
                                        sessionManager.saveCustomerInfo(
                                            name = c.fullName,
                                            phone = c.phone,
                                            address = c.address,
                                            nationality = c.nationality,
                                            maritalStatus = c.maritalStatus.name
                                        )
                                    }
                                    registrarFcmSiCorresponde()
                                    _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                                }
                                .onFailure {
                                    _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                                }
                            return@onSuccess
                        }
                    }

                    // Invitado (o PLACA sin licensePlate por algún motivo
                    // inesperado): no hay préstamo/vehículo que consultar.
                    // `partnerName` viene armado por el backend (nombre
                    // completo de la solicitud) — se guarda tal cual.
                    if (resultado.partnerName.isNotBlank()) {
                        sessionManager.saveCustomerInfo(
                            name = resultado.partnerName,
                            phone = "",
                            address = "",
                            nationality = "",
                            maritalStatus = ""
                        )
                    }
                    registrarFcmSiCorresponde()
                    _uiState.update { it.copy(isLoading = false, navigateToHome = true) }
                }
                .onFailure { error ->
                    val apiCode = (error as? ApiException)?.code
                    val fieldMsg = when (apiCode) {
                        ApiErrorCodes.INVALID_CREDENTIALS -> "Correo o contraseña incorrectos."
                        ApiErrorCodes.RATE_LIMIT_EXCEEDED -> "Demasiados intentos. Espera unos minutos."
                        else -> null
                    }
                    if (fieldMsg != null) {
                        _uiState.update {
                            it.copy(isLoading = false, isButtonEnabled = true, fieldError = fieldMsg)
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, isButtonEnabled = true) }
                        _globalError.emit(error.message ?: "Error inesperado")
                    }
                }
        }
    }

    private fun registrarFcmSiCorresponde() {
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
    }

    fun onNavigateToHomeConsumed() {
        _uiState.update { it.copy(navigateToHome = false) }
    }
}
