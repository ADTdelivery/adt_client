package com.adt.adtclient.feature.registration.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ubigeo.ProvinciaUbigeo
import com.adt.adtclient.core.ubigeo.UbigeoProvider
import com.adt.adtclient.domain.model.TipoUsuario
import com.adt.adtclient.domain.repository.RegisterClienteRepository
import com.adt.adtclient.util.ageInYears
import com.adt.adtclient.util.formatDateApi
import com.adt.adtclient.util.nowEpochMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Las 4 secciones del wizard, en el orden pedido por el usuario: primero
 * todos los datos (personales, cuenta, ubicación), al final la foto.
 * `CUENTA` (correo + contraseña) es la sección que realmente crea las
 * credenciales del usuario — sin ella el registro no sirve de nada, así que
 * va justo después de los datos personales, antes de ubicación/foto.
 * `ordinal` se usa directamente para la barra de progreso ("Paso N de 4").
 */
enum class RegisterStep {
    DATOS_PERSONALES,
    CUENTA,
    UBICACION,
    FOTO
}

private const val EDAD_MINIMA = 18
private const val EDAD_MAXIMA = 100
private const val PASSWORD_MIN_LENGTH = 8
private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

data class RegisterClientUiState(
    val step: RegisterStep = RegisterStep.DATOS_PERSONALES,
    val nombres: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = "",
    val fechaNacimientoMillis: Long? = null,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val provincias: List<ProvinciaUbigeo> = emptyList(),
    val isLoadingProvincias: Boolean = false,
    val provincia: String? = null,
    val distrito: String? = null,
    val fotoPath: String? = null,
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val submitError: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
) {
    val distritosDisponibles: List<String>
        get() = provincias.firstOrNull { it.provincia == provincia }?.distritos.orEmpty()

    // Maneja el botón "Continuar"/"Registrarme": habilitado (color + click)
    // solo cuando el paso actual ya está completo, se recalcula solo en
    // cada recomposición porque es una property, no un valor guardado en el
    // estado — así el botón reacciona en vivo mientras se llena el form, no
    // solo al tocarlo. Reusa `validateStep`, la misma función que arma los
    // mensajes de error al intentar avanzar, para que ambos caminos nunca
    // se desincronicen.
    val isCurrentStepValid: Boolean
        get() = validateStep(this, step).isEmpty()
}

class RegisterClientViewModel(
    private val ubigeoProvider: UbigeoProvider,
    private val sessionManager: SessionManager,
    private val registerClienteRepository: RegisterClienteRepository,
    private val platformActions: PlatformActions
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterClientUiState())
    val uiState: StateFlow<RegisterClientUiState> = _uiState.asStateFlow()

    init {
        loadProvincias()
    }

    private fun loadProvincias() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingProvincias = true) }
            val provincias = runCatching { ubigeoProvider.getProvincias() }.getOrDefault(emptyList())
            _uiState.update { it.copy(provincias = provincias, isLoadingProvincias = false) }
        }
    }

    // --- Paso 1: datos personales ---

    fun onNombresChanged(value: String) {
        _uiState.update { it.copy(nombres = value, fieldErrors = it.fieldErrors - "nombres") }
    }

    fun onApellidoPaternoChanged(value: String) {
        _uiState.update { it.copy(apellidoPaterno = value, fieldErrors = it.fieldErrors - "apellidoPaterno") }
    }

    fun onApellidoMaternoChanged(value: String) {
        _uiState.update { it.copy(apellidoMaterno = value, fieldErrors = it.fieldErrors - "apellidoMaterno") }
    }

    fun onFechaNacimientoSelected(epochMillis: Long) {
        _uiState.update { it.copy(fechaNacimientoMillis = epochMillis, fieldErrors = it.fieldErrors - "fechaNacimiento") }
    }

    // --- Paso 2: cuenta (correo + contraseña) ---

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email") }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            // Si ya había un error de "no coinciden", reescribir la
            // contraseña principal también lo invalida — se vuelve a
            // validar recién en el próximo goNext().
            it.copy(password = value, fieldErrors = it.fieldErrors - "password" - "confirmPassword")
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, fieldErrors = it.fieldErrors - "confirmPassword") }
    }

    // --- Paso 3: ubicación ---

    fun onProvinciaSelected(provincia: String) {
        _uiState.update {
            // Cambiar de provincia invalida el distrito ya elegido (puede no
            // existir en la nueva lista).
            it.copy(provincia = provincia, distrito = null, fieldErrors = it.fieldErrors - "provincia")
        }
    }

    fun onDistritoSelected(distrito: String) {
        _uiState.update { it.copy(distrito = distrito, fieldErrors = it.fieldErrors - "distrito") }
    }

    // --- Paso 4: foto ---

    fun onFotoCapturada(path: String) {
        _uiState.update { it.copy(fotoPath = path, fieldErrors = it.fieldErrors - "foto") }
    }

    fun onFotoDescartada() {
        _uiState.update { it.copy(fotoPath = null) }
    }

    // --- Navegación del wizard ---

    fun goBack(): Boolean {
        val current = _uiState.value.step
        val previous = when (current) {
            RegisterStep.DATOS_PERSONALES -> return false
            RegisterStep.CUENTA -> RegisterStep.DATOS_PERSONALES
            RegisterStep.UBICACION -> RegisterStep.CUENTA
            RegisterStep.FOTO -> RegisterStep.UBICACION
        }
        _uiState.update { it.copy(step = previous) }
        return true
    }

    fun goNext() {
        val state = _uiState.value
        val errors = validateStep(state, state.step)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }
        when (state.step) {
            RegisterStep.DATOS_PERSONALES -> _uiState.update { it.copy(step = RegisterStep.CUENTA) }
            RegisterStep.CUENTA -> _uiState.update { it.copy(step = RegisterStep.UBICACION) }
            RegisterStep.UBICACION -> _uiState.update { it.copy(step = RegisterStep.FOTO) }
            RegisterStep.FOTO -> submit()
        }
    }

    /** Cierra el diálogo de error genérico (`submitError`) sin tocar los `fieldErrors` de un paso. */
    fun consumeSubmitError() {
        _uiState.update { it.copy(submitError = null) }
    }

    private fun submit() {
        val state = _uiState.value
        val fecha = state.fechaNacimientoMillis ?: return
        val provincia = state.provincia ?: return
        val distrito = state.distrito ?: return
        val fotoPath = state.fotoPath ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }

            val selfieBase64 = leerArchivoComoBase64(fotoPath)
            if (selfieBase64 == null) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        step = RegisterStep.FOTO,
                        fieldErrors = mapOf("foto" to "No se pudo leer la foto, intenta de nuevo")
                    )
                }
                return@launch
            }

            registerClienteRepository.registrar(
                nombres = state.nombres.trim(),
                apellidoPaterno = state.apellidoPaterno.trim(),
                apellidoMaterno = state.apellidoMaterno.trim(),
                fechaNacimiento = formatDateApi(fecha),
                email = state.email.trim(),
                password = state.password,
                provincia = provincia,
                distrito = distrito,
                selfieBase64 = selfieBase64
            ).onSuccess { resultado ->
                // Ver context/registrar-cliente-servicios-implementados.md
                // sección 1: el registro YA deja logueado (auto-login) — no
                // hace falta un segundo request a login-email.
                sessionManager.saveToken(resultado.token)
                sessionManager.saveIsGuestUser(resultado.tipoUsuario == TipoUsuario.INVITADO)
                sessionManager.saveCustomerInfo(
                    name = listOf(resultado.nombres, resultado.apellidoPaterno, resultado.apellidoMaterno)
                        .joinToString(" ") { it.trim() }
                        .trim(),
                    phone = "",
                    address = "$distrito, $provincia",
                    nationality = "",
                    maritalStatus = ""
                )
                _uiState.update { it.copy(isSubmitting = false, submitSuccess = true) }
            }.onFailure { error ->
                val apiCode = (error as? ApiException)?.code
                val message = error.message ?: "No se pudo completar el registro. Intenta de nuevo."
                when (apiCode) {
                    ApiErrorCodes.EMAIL_DUPLICADO -> _uiState.update {
                        it.copy(isSubmitting = false, step = RegisterStep.CUENTA, fieldErrors = mapOf("email" to message))
                    }
                    ApiErrorCodes.SELFIE_MUY_GRANDE, ApiErrorCodes.SELFIE_INVALIDA -> _uiState.update {
                        it.copy(isSubmitting = false, step = RegisterStep.FOTO, fieldErrors = mapOf("foto" to message))
                    }
                    // VALIDATION_ERROR trae `error.details` por campo en la respuesta
                    // real, pero `ApiException` (compartida por toda la app, ver
                    // AuthRepositoryImpl/LoanRepositoryImpl) solo transporta
                    // code+message, no ese array — mismo límite que el resto de la
                    // app hoy, no algo nuevo de este flujo. Se muestra el mensaje
                    // genérico en el diálogo en vez de marcar el campo exacto.
                    else -> _uiState.update { it.copy(isSubmitting = false, submitError = message) }
                }
            }
        }
    }

    private suspend fun leerArchivoComoBase64(path: String): String? =
        suspendCancellableCoroutine { cont ->
            platformActions.readFileAsBase64(path) { base64 -> if (cont.isActive) cont.resume(base64) }
        }
}

/**
 * Errores del paso dado — usada tanto por `goNext()` (para mostrar los
 * mensajes al intentar avanzar) como por `RegisterClientUiState.isCurrentStepValid`
 * (para habilitar el botón en vivo). Top-level, no método del ViewModel, para
 * que la property del data class pueda llamarla sin necesitar una instancia
 * del ViewModel.
 */
private fun validateStep(state: RegisterClientUiState, step: RegisterStep): Map<String, String> {
    val errors = mutableMapOf<String, String>()
    when (step) {
        RegisterStep.DATOS_PERSONALES -> {
            if (state.nombres.isBlank()) errors["nombres"] = "Ingresa tus nombres"
            if (state.apellidoPaterno.isBlank()) errors["apellidoPaterno"] = "Ingresa tu apellido paterno"
            if (state.apellidoMaterno.isBlank()) errors["apellidoMaterno"] = "Ingresa tu apellido materno"
            val fecha = state.fechaNacimientoMillis
            if (fecha == null) {
                errors["fechaNacimiento"] = "Selecciona tu fecha de nacimiento"
            } else {
                val edad = ageInYears(fecha, nowEpochMillis())
                if (edad < EDAD_MINIMA) errors["fechaNacimiento"] = "Debes tener al menos $EDAD_MINIMA años"
                else if (edad > EDAD_MAXIMA) errors["fechaNacimiento"] = "Verifica la fecha ingresada"
            }
        }
        RegisterStep.CUENTA -> {
            val email = state.email.trim()
            if (email.isBlank()) errors["email"] = "Ingresa tu correo"
            else if (!EMAIL_REGEX.matches(email)) errors["email"] = "Ingresa un correo válido"

            if (state.password.length < PASSWORD_MIN_LENGTH) {
                errors["password"] = "Mínimo $PASSWORD_MIN_LENGTH caracteres"
            }
            if (errors["password"] == null && state.confirmPassword != state.password) {
                errors["confirmPassword"] = "Las contraseñas no coinciden"
            }
        }
        RegisterStep.UBICACION -> {
            if (state.provincia.isNullOrBlank()) errors["provincia"] = "Selecciona tu provincia"
            if (state.distrito.isNullOrBlank()) errors["distrito"] = "Selecciona tu distrito"
        }
        RegisterStep.FOTO -> {
            if (state.fotoPath.isNullOrBlank()) errors["foto"] = "Tómate una selfie para continuar"
        }
    }
    return errors
}
